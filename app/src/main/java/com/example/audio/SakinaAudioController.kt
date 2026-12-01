package com.example.audio

import android.content.Context
import android.content.Intent
import android.os.Build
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
    val masterFadeGain: Float = 1.0f
) {
    val isPlaying: Boolean get() = activeTracks.isNotEmpty()
}

object SakinaAudioController {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val _state = MutableStateFlow(AudioMixerState())
    val state: StateFlow<AudioMixerState> = _state.asStateFlow()

    private var timerJob: Job? = null

    fun toggleTrack(context: Context, trackId: String, defaultVolume: Float = 0.45f) {
        val current = _state.value.activeTracks.toMutableMap()
        if (current.containsKey(trackId)) {
            current.remove(trackId)
        } else {
            current[trackId] = defaultVolume.coerceIn(0.05f, 1.0f)
        }
        _state.update { it.copy(activeTracks = current, masterFadeGain = if (current.isEmpty()) 1.0f else it.masterFadeGain) }
        syncService(context, current.isNotEmpty())
    }

    fun playCalmPreset(context: Context) {
        val preset = mapOf(
            "freq_432" to 0.35f,
            "nat_rain" to 0.50f
        )
        _state.update { it.copy(activeTracks = preset, masterFadeGain = 1.0f) }
        syncService(context, true)
    }

    fun setTrackVolume(trackId: String, volume: Float) {
        val current = _state.value.activeTracks.toMutableMap()
        if (current.containsKey(trackId)) {
            current[trackId] = volume.coerceIn(0.02f, 1.0f)
            _state.update { it.copy(activeTracks = current) }
        }
    }

    fun stopAll(context: Context? = null) {
        timerJob?.cancel()
        timerJob = null
        _state.value = AudioMixerState()
        context?.let { syncService(it, false) }
    }

    fun startSleepTimer(context: Context, minutes: Int) {
        timerJob?.cancel()
        if (minutes <= 0) {
            _state.update { it.copy(sleepTimerRemainingSec = 0, sleepTimerTotalMin = 0, masterFadeGain = 1.0f) }
            return
        }

        val totalSec = minutes * 60
        // Smooth fade-out during the last 25% of timer (up to 60s)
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
                _state.update {
                    it.copy(
                        sleepTimerRemainingSec = remaining,
                        masterFadeGain = gain
                    )
                }
            }
            stopAll(context)
        }
    }

    private fun syncService(context: Context, shouldRun: Boolean) {
        val appCtx = context.applicationContext
        val intent = Intent(appCtx, SakinaAudioService::class.java).apply {
            action = if (shouldRun) SakinaAudioService.ACTION_START else SakinaAudioService.ACTION_STOP
        }
        runCatching {
            if (shouldRun) {
                androidx.core.content.ContextCompat.startForegroundService(appCtx, intent)
            } else {
                appCtx.stopService(intent)
            }
        }
    }
}
