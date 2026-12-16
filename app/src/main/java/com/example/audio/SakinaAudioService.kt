package com.example.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.MainActivity
import com.example.R

/**
 * Background playback for the calm sounds.
 *
 * The engine deliberately keeps playing even when the foreground notification cannot be
 * posted: a missing notification is annoying, a silent app is a bug. Any real problem is
 * pushed into [SakinaAudioController] so the UI can show it instead of failing quietly.
 */
class SakinaAudioService : Service() {

    companion object {
        private const val TAG = "SakinaAudio"
        const val ACTION_START = "com.example.audio.ACTION_START"
        const val ACTION_STOP = "com.example.audio.ACTION_STOP"
        private const val CHANNEL_ID = "sakina_audio_channel"
        private const val NOTIF_ID = 7001
        private val FALLBACK_RATES = intArrayOf(48000, 44100, 22050)
    }

    private var audioThread: Thread? = null

    @Volatile
    private var running = false

    @Volatile
    private var paused = false

    @Volatile
    private var ducked = false

    @Volatile
    private var foregroundReady = false

    @Volatile
    private var activeTrack: AudioTrack? = null

    private var wakeLock: PowerManager.WakeLock? = null
    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null
    private var lastNotificationText: String? = null

    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS -> {
                Log.i(TAG, "Audio focus lost permanently, stopping playback")
                paused = false
                SakinaAudioController.stopAll(null)
                stopPlayback()
                stopSelf()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                Log.i(TAG, "Audio focus lost temporarily, pausing")
                paused = true
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                ducked = true
                applyVolume()
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                Log.i(TAG, "Audio focus regained")
                ducked = false
                paused = false
                applyVolume()
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        SakinaAudioController.attach(this)
        SakinaAudioController.restore(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                SakinaAudioController.stopAll(null)
                stopPlayback()
                stopSelf()
                return START_NOT_STICKY
            }

            else -> {
                // A null intent means Android restarted us after the process was killed.
                if (intent == null) {
                    SakinaAudioController.restore(this)
                    if (!SakinaAudioController.state.value.isPlaying) {
                        stopSelf()
                        return START_NOT_STICKY
                    }
                }
                if (!SakinaAudioController.state.value.isPlaying) {
                    stopSelf()
                    return START_NOT_STICKY
                }
                ensureForeground()
                startAudioLoopIfNeeded()
            }
        }
        return START_STICKY
    }

    // ---------------------------------------------------------------- playback

    private fun startAudioLoopIfNeeded() {
        if (running) return
        running = true
        acquireWakeLock()
        requestFocus()
        audioThread = Thread({ renderLoop() }, "SakinaAudioThread").apply {
            priority = Thread.NORM_PRIORITY + 2
            start()
        }
    }

    private fun renderLoop() {
        var track: AudioTrack? = null
        var synth: SoundSynthesizer? = null
        var framesPerChunk = 2048
        var idleTicks = 0

        try {
            while (running) {
                val mixer = SakinaAudioController.state.value

                if (!mixer.isPlaying || paused) {
                    releaseTrack(track)
                    track = null
                    if (++idleTicks % 25 == 0) refreshNotification(mixer)
                    Thread.sleep(80)
                    continue
                }
                idleTicks = 0

                if (track == null) {
                    val built = buildTrack()
                    if (built == null) {
                        SakinaAudioController.reportError("This device refused the audio output")
                        Thread.sleep(1500)
                        continue
                    }
                    track = built.first
                    val rate = built.second
                    synth = SoundSynthesizer(rate)
                    framesPerChunk = (rate / 20).coerceIn(1024, 8192)
                    SakinaAudioController.reportEngineRate(rate)
                    Log.i(TAG, "Audio engine ready at $rate Hz, chunk=$framesPerChunk")
                    track.play()
                }

                val output = track ?: continue
                val generator = synth ?: SoundSynthesizer(44100).also { synth = it }
                val pcm = generator.renderStereoFrames(
                    frameCount = framesPerChunk,
                    activeVolumes = mixer.activeTracks,
                    masterGain = mixer.masterFadeGain
                )
                val written = output.write(pcm, 0, pcm.size)
                if (written < 0) {
                    // ERROR_DEAD_OBJECT and friends: rebuild the output and carry on.
                    Log.w(TAG, "AudioTrack write failed ($written), rebuilding output")
                    SakinaAudioController.reportError("Audio output dropped ($written)")
                    releaseTrack(track)
                    track = null
                    Thread.sleep(120)
                    continue
                }
                refreshNotification(mixer)
            }
        } catch (ie: InterruptedException) {
            // Normal stop signal
        } catch (t: Throwable) {
            Log.e(TAG, "Audio playback failed", t)
            SakinaAudioController.reportError(t.message ?: t.javaClass.simpleName)
            SakinaAudioController.stopAll(null)
        } finally {
            releaseTrack(track)
            running = false
        }
    }

    /** Builds an output stream at the device's preferred rate, then at safe fallbacks. */
    private fun buildTrack(): Pair<AudioTrack, Int>? {
        val rates = LinkedHashSet<Int>()
        val preferred = runCatching {
            audioManager?.getProperty(AudioManager.PROPERTY_OUTPUT_SAMPLE_RATE)?.toIntOrNull()
        }.getOrNull()
        if (preferred != null && preferred in 8000..192000) rates.add(preferred)
        FALLBACK_RATES.forEach { rates.add(it) }

        for (rate in rates) {
            val minBuffer = AudioTrack.getMinBufferSize(
                rate,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBuffer <= 0) {
                Log.w(TAG, "Rate $rate Hz rejected by getMinBufferSize ($minBuffer)")
                continue
            }
            val bufferBytes = maxOf(minBuffer * 2, rate / 2 * 4)
            val built = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(rate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferBytes)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.onFailure { Log.e(TAG, "AudioTrack build failed at $rate Hz", it) }.getOrNull()

            if (built != null && built.state == AudioTrack.STATE_INITIALIZED) {
                activeTrack = built
                applyVolume()
                return built to rate
            }
            runCatching { built?.release() }
        }

        // Absolute last resort: the classic constructor.
        val legacy = runCatching {
            @Suppress("DEPRECATION")
            AudioTrack(
                AudioManager.STREAM_MUSIC,
                44100,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT,
                44100 * 4,
                AudioTrack.MODE_STREAM
            )
        }.onFailure { Log.e(TAG, "Legacy AudioTrack failed", it) }.getOrNull()

        if (legacy != null && legacy.state == AudioTrack.STATE_INITIALIZED) {
            activeTrack = legacy
            applyVolume()
            return legacy to 44100
        }
        runCatching { legacy?.release() }
        return null
    }

    private fun applyVolume() {
        val level = if (ducked) 0.25f else 1.0f
        runCatching { activeTrack?.setVolume(level) }
    }

    private fun releaseTrack(track: AudioTrack?) {
        if (track == null) return
        if (activeTrack === track) activeTrack = null
        runCatching { track.pause() }
        runCatching { track.flush() }
        runCatching { track.stop() }
        runCatching { track.release() }
    }

    private fun stopPlayback() {
        running = false
        audioThread?.interrupt()
        audioThread = null
        releaseTrack(activeTrack)
        abandonFocus()
        releaseWakeLock()
        if (foregroundReady) {
            runCatching { ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE) }
            foregroundReady = false
        }
    }

    override fun onDestroy() {
        running = false
        audioThread?.interrupt()
        audioThread = null
        releaseTrack(activeTrack)
        abandonFocus()
        releaseWakeLock()
        super.onDestroy()
    }

    // ---------------------------------------------------------------- audio focus

    private fun requestFocus() {
        val am = audioManager ?: return
        val granted = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
                val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                    .setAudioAttributes(attributes)
                    .setAcceptsDelayedFocusGain(false)
                    .setOnAudioFocusChangeListener(focusListener)
                    .build()
                focusRequest = request
                am.requestAudioFocus(request)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    focusListener,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN
                )
            }
        }.onFailure { Log.w(TAG, "Audio focus request failed", it) }.getOrDefault(AudioManager.AUDIOFOCUS_REQUEST_FAILED)

        if (granted != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            // Not fatal: play anyway, the user asked for sound.
            Log.w(TAG, "Audio focus not granted ($granted), playing regardless")
        }
    }

    private fun abandonFocus() {
        val am = audioManager ?: return
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { am.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(focusListener)
            }
        }
        focusRequest = null
    }

    // ---------------------------------------------------------------- wake lock

    private fun acquireWakeLock() {
        runCatching {
            if (wakeLock == null) {
                val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
                wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Sakina::CalmAudioWakeLock")
            }
            if (wakeLock?.isHeld == false) {
                wakeLock?.acquire(4 * 60 * 60 * 1000L)
            }
        }.onFailure { Log.w(TAG, "Wake lock failed", it) }
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        }
        wakeLock = null
    }

    // ---------------------------------------------------------------- notification

    private fun ensureForeground() {
        if (foregroundReady) return
        createChannelIfNeeded()
        val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
        } else {
            0
        }
        foregroundReady = runCatching {
            ServiceCompat.startForeground(this, NOTIF_ID, buildNotification(), fgsType)
        }.onFailure { Log.e(TAG, "startForeground failed, playing without it", it) }
            .isSuccess
    }

    private fun refreshNotification(mixer: AudioMixerState) {
        if (!foregroundReady) return
        val text = notificationBody(mixer)
        if (text == lastNotificationText) return
        lastNotificationText = text
        runCatching {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(NOTIF_ID, buildNotification())
        }
    }

    private fun notificationBody(mixer: AudioMixerState): String {
        val timer = if (mixer.sleepTimerRemainingSec > 0) {
            val mins = mixer.sleepTimerRemainingSec / 60
            val secs = mixer.sleepTimerRemainingSec % 60
            String.format(java.util.Locale.US, "%02d:%02d", mins, secs)
        } else {
            null
        }
        return AudioNotificationText.body(
            SakinaAudioController.languageCode,
            mixer.activeTracks.size,
            timer
        )
    }

    private fun createChannelIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val lang = SakinaAudioController.languageCode
        val channel = NotificationChannel(
            CHANNEL_ID,
            AudioNotificationText.channelName(lang),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = AudioNotificationText.channelDescription(lang)
            setShowBadge(false)
            setSound(null, null)
            enableVibration(false)
        }
        nm.createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, SakinaAudioService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val lang = SakinaAudioController.languageCode
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_sakina)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(notificationBody(SakinaAudioController.state.value))
            .setOngoing(true)
            .setSilent(true)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
            .setContentIntent(openIntent)
            .addAction(R.drawable.ic_stat_sakina, AudioNotificationText.stopAction(lang), stopIntent)
            .build()
    }
}
