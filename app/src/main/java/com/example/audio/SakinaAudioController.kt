package com.example.audio

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.util.Log
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AudioMixerState(
    val activeTracks: Map<String, Float> = emptyMap(),
    val sleepTimerRemainingSec: Int = 0,
    val sleepTimerTotalMin: Int = 0,
    val masterFadeGain: Float = 1.0f,
    val lastError: String? = null,
    val engineSampleRate: Int = 0,
    val isPausedByUser: Boolean = false
) {
    val isPlaying: Boolean get() = activeTracks.isNotEmpty()
}

object SakinaAudioController {
    private const val TAG = "SakinaAudioController"
    private const val PREFS_NAME = "sakina_audio_state"
    private const val KEY_MIX = "active_mix"
    private const val KEY_LANG = "ui_language"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(AudioMixerState())
    val state: StateFlow<AudioMixerState> = _state.asStateFlow()

    private var timerJob: Job? = null
    private var appContext: Context? = null
    private var prefs: SharedPreferences? = null

    @Volatile
    var languageCode: String = "ar"
        private set

    fun attach(context: Context) {
        if (appContext != null) return
        val ctx = context.applicationContext
        appContext = ctx
        val store = ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = store
        languageCode = store.getString(KEY_LANG, "ar") ?: "ar"
    }

    fun setLanguageCode(code: String) {
        languageCode = if (code == "en") "en" else "ar"
        prefs?.edit()?.putString(KEY_LANG, languageCode)?.apply()
    }

    fun restore(context: Context) {
        attach(context)
        if (_state.value.activeTracks.isNotEmpty()) return
        val saved = prefs?.getString(KEY_MIX, null) ?: return
        val restored = decodeMix(saved)
        if (restored.isEmpty()) return
        Log.i(TAG, "Restored mix with ${restored.size} track(s)")
        _state.update { it.copy(activeTracks = restored, isPausedByUser = false) }
    }

    fun toggleTrack(context: Context, trackId: String, defaultVolume: Float = 0.45f) {
        attach(context)
        if (SoundCatalog.byId(trackId) == null) {
            reportError("Unknown sound: $trackId")
            return
        }
        val current = _state.value.activeTracks.toMutableMap()
        if (current.containsKey(trackId)) {
            current.remove(trackId)
        } else {
            current[trackId] = defaultVolume.coerceIn(0.05f, 1.0f)
        }
        _state.update {
            it.copy(
                activeTracks = current,
                lastError = null,
                isPausedByUser = false,
                masterFadeGain = if (current.isEmpty()) 1.0f else it.masterFadeGain
            )
        }
        persistMix(current)
        syncService(context, current.isNotEmpty())
    }

    fun playCalmPreset(context: Context) {
        attach(context)
        val preset = mapOf(
            "freq_432" to 0.35f,
            "nat_rain" to 0.50f
        )
        _state.update {
            it.copy(
                activeTracks = preset,
                masterFadeGain = 1.0f,
                lastError = null,
                isPausedByUser = false
            )
        }
        persistMix(preset)
        syncService(context, true)
    }

    fun applyEncodedMix(context: Context, tracksEncoded: String) {
        attach(context)
        val decoded = decodeMix(tracksEncoded)
        if (decoded.isEmpty()) return
        _state.update {
            it.copy(
                activeTracks = decoded,
                masterFadeGain = 1.0f,
                lastError = null,
                isPausedByUser = false
            )
        }
        persistMix(decoded)
        syncService(context, true)
    }

    fun setTrackVolume(trackId: String, volume: Float) {
        val current = _state.value.activeTracks.toMutableMap()
        if (!current.containsKey(trackId)) return
        current[trackId] = volume.coerceIn(0.02f, 1.0f)
        _state.update { it.copy(activeTracks = current) }
        persistMix(current)
    }

    fun setPaused(paused: Boolean) {
        _state.update { it.copy(isPausedByUser = paused) }
    }

    fun stopAll(context: Context? = null) {
        timerJob?.cancel()
        timerJob = null
        _state.value = AudioMixerState()
        persistMix(emptyMap())
        context?.let { syncService(it, false) }
    }

    fun startSleepTimer(context: Context, minutes: Int) {
        attach(context)
        timerJob?.cancel()
        if (minutes <= 0) {
            _state.update { it.copy(sleepTimerRemainingSec = 0, sleepTimerTotalMin = 0, masterFadeGain = 1.0f) }
            return
        }

        val totalSec = minutes * 60
        val fadeWindowSec = minOf(60, maxOf(10, totalSec / 4))

        _state.update {
            it.copy(
                sleepTimerRemainingSec = totalSec,
                sleepTimerTotalMin = minutes,
                masterFadeGain = 1.0f
            )
        }

        timerJob = scope.launch {
            var remaining = totalSec
            while (remaining > 0) {
                delay(1000L)
                remaining--
                val gain = if (remaining <= fadeWindowSec) {
                    (remaining.toFloat() / fadeWindowSec.toFloat()).coerceIn(0.01f, 1.0f)
                } else {
                    1.0f
                }
                _state.update { it.copy(sleepTimerRemainingSec = remaining, masterFadeGain = gain) }
            }
            stopAll(context)
        }
    }

    fun reportError(message: String?) {
        val safe = message?.take(160) ?: return
        Log.w(TAG, "Audio engine problem: $safe")
        _state.update { it.copy(lastError = safe) }
    }

    fun reportEngineRate(rate: Int) {
        if (rate <= 0) return
        if (_state.value.engineSampleRate != rate) {
            _state.update { it.copy(engineSampleRate = rate, lastError = null) }
        }
    }

    fun clearError() {
        if (_state.value.lastError != null) _state.update { it.copy(lastError = null) }
    }

    fun encodeMix(mix: Map<String, Float>): String =
        mix.entries.joinToString(";") { "${it.key}=${it.value}" }

    fun decodeMix(raw: String): Map<String, Float> {
        if (raw.isBlank()) return emptyMap()
        val result = LinkedHashMap<String, Float>()
        raw.split(";").forEach { part ->
            val bits = part.split("=")
            if (bits.size == 2) {
                val id = bits[0].trim()
                val vol = bits[1].trim().toFloatOrNull()
                if (vol != null && SoundCatalog.byId(id) != null) {
                    result[id] = vol.coerceIn(0.02f, 1.0f)
                }
            }
        }
        return result
    }

    private fun persistMix(mix: Map<String, Float>) {
        prefs?.edit()?.putString(KEY_MIX, encodeMix(mix))?.apply()
    }

    private fun syncService(context: Context, shouldRun: Boolean) {
        attach(context)
        val appCtx = context.applicationContext
        val intent = Intent(appCtx, SakinaAudioService::class.java).apply {
            action = if (shouldRun) SakinaAudioService.ACTION_START else SakinaAudioService.ACTION_STOP
        }
        if (!shouldRun) {
            runCatching { appCtx.stopService(intent) }
                .onFailure { Log.w(TAG, "stopService failed", it) }
            return
        }
        val foregroundOk = runCatching {
            ContextCompat.startForegroundService(appCtx, intent)
        }.onFailure { Log.w(TAG, "startForegroundService refused, trying startService", it) }
            .isSuccess

        if (!foregroundOk) {
            val plainOk = runCatching { appCtx.startService(intent) }
                .onFailure { Log.e(TAG, "startService failed too", it) }
                .isSuccess
            if (!plainOk) reportError("Service start failed")
        }
    }
}

internal object AudioNotificationText {
    fun body(lang: String, trackCount: Int, timerText: String?, paused: Boolean = false): String {
        val base = when {
            paused && lang == "ar" -> "متوقف مؤقتاً"
            paused -> "Paused"
            lang == "ar" -> "الصوت شغال"
            else -> "Playing"
        }
        val suffix = if (trackCount > 1) {
            if (lang == "ar") " ($trackCount أصوات)" else " ($trackCount sounds)"
        } else ""
        val timer = if (timerText != null) " · $timerText" else ""
        return base + suffix + timer
    }

    fun pauseAction(lang: String): String = if (lang == "ar") "إيقاف مؤقت" else "Pause"
    fun resumeAction(lang: String): String = if (lang == "ar") "تشغيل" else "Resume"
    fun stopAction(lang: String): String = if (lang == "ar") "إيقاف" else "Stop"
}
