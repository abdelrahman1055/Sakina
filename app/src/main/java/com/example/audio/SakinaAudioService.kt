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
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.example.MainActivity
import com.example.R

class SakinaAudioService : Service() {

    companion object {
        private const val TAG = "SakinaAudioService"
        const val ACTION_START = "com.example.audio.ACTION_START"
        const val ACTION_STOP = "com.example.audio.ACTION_STOP"
        private const val CHANNEL_ID = "sakina_audio_channel"
        private const val NOTIF_ID = 7001
        private const val SAMPLE_RATE = 44100
    }

    private var audioThread: Thread? = null
    @Volatile
    private var running = false
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                SakinaAudioController.stopAll(null)
                stopPlaybackAndSelf()
                return START_NOT_STICKY
            }
            else -> {
                createChannelIfNeeded()
                val foregroundStarted = runCatching {
                    val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
                    } else {
                        0
                    }
                    ServiceCompat.startForeground(this, NOTIF_ID, buildNotification(), fgsType)
                }.onFailure { e ->
                    Log.e(TAG, "Failed to promote foreground service", e)
                }.isSuccess

                if (!foregroundStarted) {
                    SakinaAudioController.stopAll(null)
                    stopSelf()
                    return START_NOT_STICKY
                }
                startAudioLoopIfNeeded()
            }
        }
        return START_STICKY
    }

    private fun startAudioLoopIfNeeded() {
        if (running) return
        running = true
        acquireWakeLock()

        audioThread = Thread({
            var track: AudioTrack? = null
            try {
                val minBufBytes = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_STEREO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val safeBufBytes = if (minBufBytes <= 0) 8192 else minBufBytes.coerceAtLeast(8192)
                val framesPerChunk = (safeBufBytes / 4).coerceIn(1024, 8192)
                val synth = SoundSynthesizer(SAMPLE_RATE)

                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                            .build()
                    )
                    .setBufferSizeInBytes(framesPerChunk * 4 * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()

                while (running) {
                    val mixer = SakinaAudioController.state.value
                    if (!mixer.isPlaying) {
                        Thread.sleep(60)
                        continue
                    }
                    val pcm = synth.renderStereoFrames(
                        frameCount = framesPerChunk,
                        activeVolumes = mixer.activeTracks,
                        masterGain = mixer.masterFadeGain
                    )
                    val written = track.write(pcm, 0, pcm.size)
                    if (written < 0) {
                        Log.w(TAG, "AudioTrack write returned $written")
                        Thread.sleep(50)
                    }
                }
            } catch (ie: InterruptedException) {
                // Normal stop signal
            } catch (t: Throwable) {
                Log.e(TAG, "Audio playback error", t)
                SakinaAudioController.stopAll(null)
            } finally {
                runCatching { track?.stop() }
                runCatching { track?.release() }
                running = false
            }
        }, "SakinaAudioThread").apply {
            priority = Thread.MAX_PRIORITY
            start()
        }
    }

    private fun stopPlaybackAndSelf() {
        running = false
        audioThread?.interrupt()
        audioThread = null
        releaseWakeLock()
        runCatching { ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE) }
        stopSelf()
    }

    override fun onDestroy() {
        running = false
        audioThread?.interrupt()
        audioThread = null
        releaseWakeLock()
        super.onDestroy()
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
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        }
    }

    private fun createChannelIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val ch = NotificationChannel(
                CHANNEL_ID,
                "Sakina Calm Audio",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                setShowBadge(false)
                setSound(null, null)
            }
            nm.createNotificationChannel(ch)
        }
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

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_sakina)
            .setContentTitle(getString(R.string.app_name))
            .setContentText("الأصوات الهادئة شغالة في الخلفية")
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(openIntent)
            .addAction(0, "إيقاف", stopIntent)
            .build()
    }
}
