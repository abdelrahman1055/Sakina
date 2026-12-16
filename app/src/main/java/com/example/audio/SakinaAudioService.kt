package com.example.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.MainActivity
import com.example.R

/**
 * Background playback for calm sounds with MediaSession lock-screen controls,
 * becoming-noisy protection, audio focus management, and automatic clean shutdown.
 */
class SakinaAudioService : Service() {

    companion object {
        private const val TAG = "SakinaAudio"
        const val ACTION_START = "com.example.audio.ACTION_START"
        const val ACTION_STOP = "com.example.audio.ACTION_STOP"
        const val ACTION_TOGGLE_PAUSE = "com.example.audio.ACTION_TOGGLE_PAUSE"
        private const val CHANNEL_ID = "sakina_audio_channel"
        private const val NOTIF_ID = 7001
        private val FALLBACK_RATES = intArrayOf(48000, 44100, 22050)
    }

    private var audioThread: Thread? = null

    @Volatile
    private var running = false

    @Volatile
    private var focusPaused = false

    @Volatile
    private var ducked = false

    @Volatile
    private var foregroundReady = false

    @Volatile
    private var activeTrack: AudioTrack? = null

    private var wakeLock: PowerManager.WakeLock? = null
    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null
    private var mediaSession: MediaSession? = null
    private var lastNotificationText: String? = null
    private var noisyReceiverRegistered = false

    private val noisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                Log.i(TAG, "Audio becoming noisy (headphones unplugged); pausing")
                SakinaAudioController.setPaused(true)
                updateMediaSessionState(isPlayingNow = false)
                refreshNotification(SakinaAudioController.state.value, force = true)
            }
        }
    }

    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS -> {
                Log.i(TAG, "Audio focus lost permanently, stopping playback")
                focusPaused = false
                SakinaAudioController.stopAll(null)
                stopPlayback()
                stopSelf()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                Log.i(TAG, "Audio focus lost temporarily, pausing")
                focusPaused = true
                updateMediaSessionState(isPlayingNow = false)
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                ducked = true
                applyVolume()
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                Log.i(TAG, "Audio focus regained")
                ducked = false
                focusPaused = false
                applyVolume()
                updateMediaSessionState(isPlayingNow = !SakinaAudioController.state.value.isPausedByUser)
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        SakinaAudioController.attach(this)
        SakinaAudioController.restore(this)
        setupMediaSession()
        registerNoisyReceiver()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                SakinaAudioController.stopAll(null)
                stopPlayback()
                stopSelf()
                return START_NOT_STICKY
            }

            ACTION_TOGGLE_PAUSE -> {
                val nowPaused = !SakinaAudioController.state.value.isPausedByUser
                SakinaAudioController.setPaused(nowPaused)
                updateMediaSessionState(isPlayingNow = !nowPaused)
                refreshNotification(SakinaAudioController.state.value, force = true)
                return START_STICKY
            }

            else -> {
                if (intent == null) {
                    SakinaAudioController.restore(this)
                }
                if (!SakinaAudioController.state.value.isPlaying) {
                    stopPlayback()
                    stopSelf()
                    return START_NOT_STICKY
                }
                ensureForeground()
                updateMediaSessionState(isPlayingNow = !SakinaAudioController.state.value.isPausedByUser)
                startAudioLoopIfNeeded()
            }
        }
        return START_STICKY
    }

    private fun setupMediaSession() {
        runCatching {
            val session = MediaSession(this, "SakinaCalmAudio").apply {
                setCallback(object : MediaSession.Callback() {
                    override fun onPlay() {
                        SakinaAudioController.setPaused(false)
                        focusPaused = false
                        requestFocus()
                        updateMediaSessionState(true)
                        refreshNotification(SakinaAudioController.state.value, force = true)
                    }

                    override fun onPause() {
                        SakinaAudioController.setPaused(true)
                        updateMediaSessionState(false)
                        refreshNotification(SakinaAudioController.state.value, force = true)
                    }

                    override fun onStop() {
                        SakinaAudioController.stopAll(null)
                        stopPlayback()
                        stopSelf()
                    }
                })
                isActive = true
            }
            mediaSession = session
            updateMediaSessionMetadata()
        }.onFailure { Log.w(TAG, "MediaSession init failed", it) }
    }

    private fun updateMediaSessionMetadata() {
        val session = mediaSession ?: return
        runCatching {
            val meta = MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, getString(R.string.app_name))
                .putString(
                    MediaMetadata.METADATA_KEY_ARTIST,
                    getString(R.string.channel_audio_name)
                )
                .build()
            session.setMetadata(meta)
        }
    }

    private fun updateMediaSessionState(isPlayingNow: Boolean) {
        val session = mediaSession ?: return
        runCatching {
            val actions = PlaybackState.ACTION_PLAY or
                PlaybackState.ACTION_PAUSE or
                PlaybackState.ACTION_PLAY_PAUSE or
                PlaybackState.ACTION_STOP
            val state = if (isPlayingNow) {
                PlaybackState.STATE_PLAYING
            } else if (SakinaAudioController.state.value.isPlaying) {
                PlaybackState.STATE_PAUSED
            } else {
                PlaybackState.STATE_STOPPED
            }
            val playbackState = PlaybackState.Builder()
                .setActions(actions)
                .setState(state, PlaybackState.PLAYBACK_POSITION_UNKNOWN, 1.0f)
                .build()
            session.setPlaybackState(playbackState)
        }
    }

    private fun registerNoisyReceiver() {
        if (noisyReceiverRegistered) return
        runCatching {
            val filter = IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(noisyReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("UnspecifiedRegisterReceiverFlag")
                registerReceiver(noisyReceiver, filter)
            }
            noisyReceiverRegistered = true
        }
    }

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

        try {
            while (running) {
                val mixer = SakinaAudioController.state.value
                val userPaused = mixer.isPausedByUser || focusPaused

                if (!mixer.isPlaying) {
                    // Let any remaining short 45ms fade-out finish cleanly, then shut down service & WakeLock.
                    val generator = synth
                    if (track != null && generator != null && generator.hasFadingTracks()) {
                        val pcm = generator.renderStereoFrames(framesPerChunk, emptyMap(), 1.0f)
                        track.write(pcm, 0, pcm.size)
                        continue
                    }
                    releaseTrack(track)
                    track = null
                    running = false
                    stopPlaybackFromLoop()
                    break
                }

                if (userPaused) {
                    releaseTrack(track)
                    track = null
                    refreshNotification(mixer)
                    Thread.sleep(160)
                    continue
                }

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

    private fun stopPlaybackFromLoop() {
        abandonFocus()
        releaseWakeLock()
        updateMediaSessionState(false)
        if (foregroundReady) {
            runCatching { ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE) }
            foregroundReady = false
        }
        stopSelf()
    }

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
            if (minBuffer <= 0) continue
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
        updateMediaSessionState(false)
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
        if (noisyReceiverRegistered) {
            runCatching { unregisterReceiver(noisyReceiver) }
            noisyReceiverRegistered = false
        }
        runCatching {
            mediaSession?.isActive = false
            mediaSession?.release()
        }
        mediaSession = null
        super.onDestroy()
    }

    private fun requestFocus() {
        val am = audioManager ?: return
        runCatching {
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
                am.requestAudioFocus(focusListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN)
            }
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

    private fun refreshNotification(mixer: AudioMixerState, force: Boolean = false) {
        if (!foregroundReady) return
        val text = notificationBody(mixer)
        if (!force && text == lastNotificationText) return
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
            timer,
            paused = mixer.isPausedByUser || focusPaused
        )
    }

    private fun createChannelIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.channel_audio_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.channel_audio_desc)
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
        val togglePauseIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, SakinaAudioService::class.java).apply { action = ACTION_TOGGLE_PAUSE },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, SakinaAudioService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val lang = SakinaAudioController.languageCode
        val mixer = SakinaAudioController.state.value
        val isPaused = mixer.isPausedByUser || focusPaused
        val pauseLabel = if (isPaused) AudioNotificationText.resumeAction(lang) else AudioNotificationText.pauseAction(lang)

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_sakina)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(notificationBody(mixer))
            .setOngoing(!isPaused)
            .setSilent(true)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
            .setContentIntent(openIntent)
            .addAction(R.drawable.ic_stat_sakina, pauseLabel, togglePauseIntent)
            .addAction(R.drawable.ic_stat_sakina, AudioNotificationText.stopAction(lang), stopIntent)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            mediaSession?.sessionToken?.let { token ->
                val mediaStyle = Notification.MediaStyle().setMediaSession(token)
                val platformBuilder = Notification.Builder(this, CHANNEL_ID)
                    .setSmallIcon(R.drawable.ic_stat_sakina)
                    .setContentTitle(getString(R.string.app_name))
                    .setContentText(notificationBody(mixer))
                    .setOngoing(!isPaused)
                    .setShowWhen(false)
                    .setCategory(Notification.CATEGORY_TRANSPORT)
                    .setContentIntent(openIntent)
                    .addAction(Notification.Action.Builder(null, pauseLabel, togglePauseIntent).build())
                    .addAction(Notification.Action.Builder(null, AudioNotificationText.stopAction(lang), stopIntent).build())
                    .setStyle(mediaStyle)
                return platformBuilder.build()
            }
        }

        return builder.build()
    }
}
