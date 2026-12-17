package com.example.sleep

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Calendar
import java.util.Locale
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * One measured minute of the night.
 *
 * Only loudness numbers are kept here. Sakina never stores, writes or uploads audio:
 * the microphone stream is measured in memory and thrown away second by second.
 */
data class SleepAudioMinute(
    val minuteEpoch: Long,
    val averageDb: Double,
    val peakDb: Double,
    val loudSeconds: Int
)

/** A whole night of measured minutes. [endedAt] is null while the night is still running. */
data class SleepAudioNight(
    val startedAt: Long,
    val endedAt: Long?,
    val minutes: List<SleepAudioMinute>
)

/** What we work out from the measured night: when he slept, how long, and how broken. */
data class SleepAudioSummary(
    val startedAt: Long,
    val endedAt: Long,
    val sleepMinutes: Int,
    val awakeMinutes: Int,
    val awakenings: Int,
    val onsetAfterMinutes: Int,
    val thresholdDb: Double,
    val quietAverageDb: Double
) {
    val measuredHours: Float
        get() = (sleepMinutes / 60f * 10f).roundToInt() / 10f

    val timeInBedHours: Float
        get() = (((endedAt - startedAt) / 3_600_000f) * 10f).roundToInt() / 10f

    /** 1..5, derived from how broken the night sounded. Never a medical judgement. */
    val quality: Int
        get() {
            val afterOnset = sleepMinutes + awakeMinutes
            val ratio = if (afterOnset <= 0) 1f else sleepMinutes.toFloat() / afterOnset
            var score = 5
            if (awakenings >= 2) score -= 1
            if (awakenings >= 5) score -= 1
            if (ratio < 0.85f) score -= 1
            if (ratio < 0.70f) score -= 1
            return score.coerceIn(1, 5)
        }
}

object SleepAudioAnalysis {

    /** Silence floor in dBFS, so a dead-quiet room never reads as minus infinity. */
    const val FLOOR_DB = -90.0

    /** dBFS of one chunk of 16-bit samples. */
    fun dbfs(energy: Double, samples: Int): Double {
        if (samples <= 0 || energy <= 0.0) return FLOOR_DB
        val rms = kotlin.math.sqrt(energy / samples)
        if (rms <= 0.0) return FLOOR_DB
        val db = 20.0 * log10(rms / 32768.0)
        return if (db.isFinite()) max(FLOOR_DB, db) else FLOOR_DB
    }

    fun energy(samples: ShortArray, count: Int): Double {
        var sum = 0.0
        for (i in 0 until count) {
            val v = samples[i].toDouble()
            sum += v * v
        }
        return sum
    }

    /**
     * Turns a measured night into sleep/wake periods.
     *
     * The threshold is adaptive: a quiet bedroom and a noisy one are both handled by taking
     * the night's own median loudness and treating anything clearly above it as noise.
     */
    fun summarize(night: SleepAudioNight): SleepAudioSummary? {
        val minutes = night.minutes.sortedBy { it.minuteEpoch }
        if (minutes.size < 5) return null
        val ended = night.endedAt ?: minutes.last().minuteEpoch * 1000L

        val sortedDb = minutes.map { it.averageDb }.sorted()
        val median = sortedDb[sortedDb.size / 2]
        val threshold = (median + 12.0).coerceIn(-60.0, -35.0)

        val loud = minutes.map { it.averageDb > threshold }

        // Sleep onset: the first run of 8 quiet minutes (a person settling in makes noise).
        var onsetIndex = 0
        run {
            var runStart = -1
            for (i in loud.indices) {
                if (!loud[i]) {
                    if (runStart < 0) runStart = i
                    if (i - runStart + 1 >= 8) {
                        onsetIndex = runStart
                        return@run
                    }
                } else {
                    runStart = -1
                }
            }
            onsetIndex = 0
        }

        var sleepMinutes = 0
        var awakeMinutes = 0
        var awakenings = 0
        var loudRun = 0
        for (i in onsetIndex until minutes.size) {
            if (loud[i]) {
                awakeMinutes++
                loudRun++
            } else {
                sleepMinutes++
                if (loudRun >= 2) awakenings++
                loudRun = 0
            }
        }
        if (loudRun >= 2) awakenings++

        val quietValues = minutes.filterIndexed { index, m -> index >= onsetIndex && m.averageDb <= threshold }
            .map { it.averageDb }
        val quietAverage = if (quietValues.isEmpty()) median else quietValues.average()

        return SleepAudioSummary(
            startedAt = night.startedAt,
            endedAt = ended,
            sleepMinutes = sleepMinutes,
            awakeMinutes = awakeMinutes,
            awakenings = awakenings,
            onsetAfterMinutes = onsetIndex,
            thresholdDb = threshold,
            quietAverageDb = quietAverage
        )
    }
}

/**
 * Reads and writes the measured nights on the device. One small JSON file per night,
 * kept in the app's private storage, pruned after 30 nights.
 */
object SleepAudioStore {

    private const val DIR_NAME = "sleep_audio"
    private const val MAX_NIGHTS = 30

    private fun dir(context: Context): File =
        File(context.applicationContext.filesDir, DIR_NAME).apply { if (!exists()) mkdirs() }

    private fun fileFor(context: Context, startedAt: Long): File =
        File(dir(context), "night_$startedAt.json")

    fun write(context: Context, night: SleepAudioNight) {
        runCatching {
            val root = JSONObject()
            root.put("version", 1)
            root.put("startedAt", night.startedAt)
            night.endedAt?.let { root.put("endedAt", it) }
            val arr = JSONArray()
            night.minutes.forEach { m ->
                arr.put(
                    JSONObject().apply {
                        put("t", m.minuteEpoch)
                        put("avg", m.averageDb)
                        put("peak", m.peakDb)
                        put("loud", m.loudSeconds)
                    }
                )
            }
            root.put("minutes", arr)
            fileFor(context, night.startedAt).writeText(root.toString())
        }
    }

    fun read(context: Context, file: File): SleepAudioNight? = runCatching {
        val root = JSONObject(file.readText())
        val arr = root.optJSONArray("minutes") ?: JSONArray()
        val minutes = ArrayList<SleepAudioMinute>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            minutes.add(
                SleepAudioMinute(
                    minuteEpoch = o.optLong("t", 0L),
                    averageDb = o.optDouble("avg", SleepAudioAnalysis.FLOOR_DB),
                    peakDb = o.optDouble("peak", SleepAudioAnalysis.FLOOR_DB),
                    loudSeconds = o.optInt("loud", 0)
                )
            )
        }
        SleepAudioNight(
            startedAt = root.optLong("startedAt", 0L),
            endedAt = if (root.has("endedAt")) root.optLong("endedAt") else null,
            minutes = minutes
        )
    }.getOrNull()

    fun nights(context: Context): List<SleepAudioNight> {
        val files = dir(context).listFiles { f -> f.name.startsWith("night_") && f.name.endsWith(".json") }
            ?: return emptyList()
        return files.mapNotNull { read(context, it) }
            .filter { it.minutes.isNotEmpty() }
            .sortedByDescending { it.startedAt }
    }

    /** The night that is still being measured, if any. */
    fun activeNight(context: Context): SleepAudioNight? =
        nights(context).firstOrNull { it.endedAt == null }

    fun latestSummary(context: Context): SleepAudioSummary? {
        val last = nights(context).firstOrNull { it.endedAt != null } ?: return null
        return SleepAudioAnalysis.summarize(last)
    }

    fun prune(context: Context) {
        val files = dir(context).listFiles { f -> f.name.startsWith("night_") && f.name.endsWith(".json") }
            ?: return
        files.sortedByDescending { it.lastModified() }.drop(MAX_NIGHTS).forEach { runCatching { it.delete() } }
    }

    fun timeOfDay(epochMillis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
        return String.format(Locale.US, "%02d:%02d", cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
    }
}
