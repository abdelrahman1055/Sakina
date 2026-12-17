package com.example.sleep

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.SakinaDatabase
import com.example.data.SakinaRepository
import com.example.data.SleepEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import kotlin.math.max

/** What the sleep screen shows about the microphone tracker. */
data class SleepAudioState(
    val isRunning: Boolean = false,
    val startedAt: Long = 0L
)

/** Lets the UI start and stop the tracker without touching the service directly. */
object SleepAudioController {
    private val _state = MutableStateFlow(SleepAudioState())
    val state: StateFlow<SleepAudioState> = _state

    fun start(context: Context, languageCode: String) {
        val intent = Intent(context, SleepAudioService::class.java).apply {
            action = SleepAudioService.ACTION_START
            putExtra(SleepAudioService.EXTRA_LANG, languageCode)
        }
        runCatching { ContextCompat.startForegroundService(context, intent) }
            .onFailure { Log.e("SakinaSleepMic", "Could not start sleep tracker", it) }
    }

    fun stop(context: Context) {
        runCatching {
            context.startService(
                Intent(context, SleepAudioService::class.java).apply {
                    action = SleepAudioService.ACTION_STOP
                }
            )
        }
        _state.value = SleepAudioState()
    }

    internal fun markStarted(startedAt: Long) {
        _state.value = SleepAudioState(isRunning = true, startedAt = startedAt)
    }

    internal fun markStopped() {
        _state.value = SleepAudioState()
    }
}

/** Notification copy, kept out of resources so it follows the app language like the audio player. */
internal object SleepMicNotificationText {
    private fun isEnglish(lang: String) = lang.equals("en", ignoreCase = true)

    fun title(lang: String): String =
        if (isEnglish(lang)) "Sakina is listening to your night" else "سكينة بتتابع نومك"

    fun body(lang: String, elapsedMinutes: Int): String = if (isEnglish(lang)) {
        "Measuring room loudness only - no audio is saved. $elapsedMinutes min so far."
    } else {
        "بتقيس مستوى الصوت بس، مفيش أي تسجيل للكلام. عدّى $elapsedMinutes دقيقة."
    }

    fun stop(lang: String): String = if (isEnglish(lang)) "Stop" else "وقف التتبع"
}

/**
 * Foreground microphone service that estimates sleep and wake periods from how loud the room is.
 *
 * The audio stream is measured in memory, second by second, and dropped immediately: only
 * loudness numbers per minute are written to the device. Nothing is recorded, stored or uploaded.
 */
class SleepAudioService : Service() {

    companion object {
        private const val TAG = "SakinaSleepMic"
        const val ACTION_START = "com.example.sleep.ACTION_START"
        const val ACTION_STOP = "com.example.sleep.ACTION_STOP"
        const val EXTRA_LANG = "lang"

        private const val CHANNEL_ID = "sakina_sleep_mic"
        private const val NOTIF_ID = 7101
        private const val SAMPLE_RATE = 16000
        private const val FRAMES_PER_SECOND = 10
        private const val MAX_HOURS = 10
        private const val LOUD_SECOND_DB = -50.0
    }

    @Volatile
    private var running = false

    @Volatile
    private var finalized = false

    @Volatile
    private var language = "ar"

    @Volatile
    private var foregroundReady = false

    @Volatile
    private var lastNotifiedMinute = -1

    private var worker: Thread? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var night: SleepAudioNight? = null
    private val minutes = ArrayList<SleepAudioMinute>()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            finishAndStop()
            return START_NOT_STICKY
        }

        language = intent?.getStringExtra(EXTRA_LANG) ?: language
        ensureForeground()

        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECORD_AUDIO) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            Log.w(TAG, "Microphone permission missing, stopping")
            finishAndStop()
            return START_NOT_STICKY
        }

        startRecording()
        return START_STICKY
    }

    private fun startRecording() {
        if (running) return
        finalized = false
        running = true
        closeDanglingNights()
        val startedAt = System.currentTimeMillis()
        minutes.clear()
        night = SleepAudioNight(startedAt = startedAt, endedAt = null, minutes = emptyList())
        acquireWakeLock()
        SleepAudioController.markStarted(startedAt)
        worker = Thread({ recordLoop(startedAt) }, "SakinaSleepMic").apply {
            priority = Thread.NORM_PRIORITY + 1
            start()
        }
    }

    private fun recordLoop(startedAt: Long) {
        var recorder: AudioRecord? = null
        try {
            val minBuffer = AudioRecord.getMinBufferSize(
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val bufferBytes = if (minBuffer > 0) max(minBuffer, SAMPLE_RATE * 2) else SAMPLE_RATE * 2
            recorder = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferBytes
            )
            if (recorder.state != AudioRecord.STATE_INITIALIZED) {
                Log.e(TAG, "Microphone could not be opened")
                return
            }
            recorder.startRecording()

            val frame = ShortArray(SAMPLE_RATE / FRAMES_PER_SECOND)
            var frameSum = 0.0
            var frameCount = 0
            var secondPeak = SleepAudioAnalysis.FLOOR_DB
            var secondsInMinute = 0
            var minuteSum = 0.0
            var minutePeak = SleepAudioAnalysis.FLOOR_DB
            var minuteLoud = 0
            var minuteStart = System.currentTimeMillis() / 1000L

            while (running) {
                val read = recorder.read(frame, 0, frame.size)
                if (read <= 0) {
                    if (read < 0) Thread.sleep(200)
                    continue
                }
                val db = SleepAudioAnalysis.dbfs(SleepAudioAnalysis.energy(frame, read), read)
                frameSum += db
                frameCount++
                if (db > secondPeak) secondPeak = db

                if (frameCount >= FRAMES_PER_SECOND) {
                    val secondAverage = frameSum / frameCount
                    secondsInMinute++
                    minuteSum += secondAverage
                    if (secondPeak > minutePeak) minutePeak = secondPeak
                    if (secondAverage > LOUD_SECOND_DB) minuteLoud++
                    frameSum = 0.0
                    frameCount = 0
                    secondPeak = SleepAudioAnalysis.FLOOR_DB

                    if (secondsInMinute >= 60) {
                        minutes.add(
                            SleepAudioMinute(
                                minuteEpoch = minuteStart,
                                averageDb = minuteSum / secondsInMinute,
                                peakDb = minutePeak,
                                loudSeconds = minuteLoud
                            )
                        )
                        persistPartial()
                        notifyProgress(minutes.size)
                        secondsInMinute = 0
                        minuteSum = 0.0
                        minutePeak = SleepAudioAnalysis.FLOOR_DB
                        minuteLoud = 0
                        minuteStart = System.currentTimeMillis() / 1000L
                    }
                }

                if (System.currentTimeMillis() - startedAt > MAX_HOURS * 3_600_000L) {
                    Log.i(TAG, "Reached the maximum tracking length, stopping")
                    break
                }
            }
        } catch (ie: InterruptedException) {
            // Normal stop
        } catch (t: Throwable) {
            Log.e(TAG, "Sleep tracking failed", t)
        } finally {
            runCatching {
                recorder?.stop()
            }
            runCatching {
                recorder?.release()
            }
            if (running) {
                // The loop ended on its own (max length or microphone error).
                Handler(Looper.getMainLooper()).post { finishAndStop() }
            }
        }
    }

    private fun persistPartial() {
        val current = night ?: return
        val snapshot = current.copy(minutes = minutes.toList())
        night = snapshot
        SleepAudioStore.write(this, snapshot)
    }

    private fun notifyProgress(minuteCount: Int) {
        if (!foregroundReady) return
        if (minuteCount % 10 != 0 || minuteCount == lastNotifiedMinute) return
        lastNotifiedMinute = minuteCount
        runCatching {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(NOTIF_ID, buildNotification(minuteCount))
        }
    }

    private fun finishAndStop() {
        running = false
        runCatching { worker?.interrupt() }
        runCatching { worker?.join(3000) }
        worker = null
        finalizeNight()
        releaseWakeLock()
        SleepAudioController.markStopped()
        if (foregroundReady) {
            runCatching { ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE) }
            foregroundReady = false
        }
        stopSelf()
    }

    private fun finalizeNight() {
        if (finalized) return
        finalized = true
        val current = night ?: return
        if (current.minutes.isEmpty()) return

        val ended = current.copy(endedAt = System.currentTimeMillis(), minutes = minutes.toList())
        night = ended
        SleepAudioStore.write(this, ended)
        SleepAudioStore.prune(this)

        val summary = SleepAudioAnalysis.summarize(ended) ?: return
        val entry = SleepEntry(
            dateIso = SakinaRepository.todayIso(summary.endedAt),
            timestamp = summary.startedAt,
            bedTime = SleepAudioStore.timeOfDay(summary.startedAt),
            wakeTime = SleepAudioStore.timeOfDay(summary.endedAt),
            durationHours = summary.measuredHours,
            awakenings = summary.awakenings,
            quality = summary.quality,
            hadCaffeine = false,
            usedPhone = false
        )
        val saver = Thread {
            runCatching {
                runBlocking {
                    SakinaDatabase.getInstance(applicationContext).sakinaDao().insertSleep(entry)
                }
            }.onFailure { Log.e(TAG, "Could not save the measured night", it) }
        }
        saver.start()
        runCatching { saver.join(6000) }
    }

    /** A previous run that was killed mid-night leaves a partial file; close it so it can be read. */
    private fun closeDanglingNights() {
        runCatching {
            SleepAudioStore.nights(this).filter { it.endedAt == null }.forEach { stale ->
                if (stale.minutes.isNotEmpty()) {
                    val end = stale.minutes.last().minuteEpoch * 1000L + 60_000L
                    SleepAudioStore.write(this, stale.copy(endedAt = end))
                }
            }
        }
    }

    private fun ensureForeground() {
        if (foregroundReady) return
        createChannelIfNeeded()
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
        } else {
            0
        }
        foregroundReady = runCatching {
            ServiceCompat.startForeground(this, NOTIF_ID, buildNotification(minutes.size), type)
        }.onFailure { Log.e(TAG, "startForeground failed", it) }.isSuccess
    }

    private fun buildNotification(elapsedMinutes: Int): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, SleepAudioService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_sakina)
            .setContentTitle(SleepMicNotificationText.title(language))
            .setContentText(SleepMicNotificationText.body(language, elapsedMinutes))
            .setOngoing(true)
            .setSilent(true)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setContentIntent(openIntent)
            .addAction(
                R.drawable.ic_stat_sakina,
                SleepMicNotificationText.stop(language),
                stopIntent
            )
            .build()
    }

    private fun createChannelIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.channel_sleep_mic_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.channel_sleep_mic_desc)
            setShowBadge(false)
            setSound(null, null)
            enableVibration(false)
        }
        nm.createNotificationChannel(channel)
    }

    private fun acquireWakeLock() {
        runCatching {
            if (wakeLock == null) {
                val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
                wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Sakina::SleepMicWakeLock")
            }
            if (wakeLock?.isHeld == false) {
                wakeLock?.acquire(MAX_HOURS * 3_600_000L)
            }
        }.onFailure { Log.w(TAG, "Wake lock failed", it) }
    }

    private fun releaseWakeLock() {
        runCatching { if (wakeLock?.isHeld == true) wakeLock?.release() }
        wakeLock = null
    }

    override fun onDestroy() {
        running = false
        runCatching { worker?.interrupt() }
        worker = null
        finalizeNight()
        releaseWakeLock()
        SleepAudioController.markStopped()
        super.onDestroy()
    }
}
