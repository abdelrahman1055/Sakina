package com.example.sleep

import android.content.Context
import android.os.Build
import androidx.activity.result.contract.ActivityResultContract
import androidx.health.connect.client.HealthConnectClient
import androidx.health.connect.client.PermissionController
import androidx.health.connect.client.permission.HealthPermission
import androidx.health.connect.client.records.SleepSessionRecord
import androidx.health.connect.client.request.ReadRecordsRequest
import androidx.health.connect.client.time.TimeRangeFilter
import com.example.data.SakinaDatabase
import com.example.data.SakinaRepository
import com.example.data.SleepEntry
import java.time.Instant
import java.time.temporal.ChronoUnit

/** One sleep session that came from the watch through Health Connect. */
data class HealthSleepSession(
    val startMillis: Long,
    val endMillis: Long,
    val title: String?,
    val awakeMinutes: Int,
    val awakeCount: Int
)

/** What happened when we asked Health Connect for the watch's nights. */
data class HealthSleepImportResult(
    val added: Int = 0,
    val skipped: Int = 0,
    val failed: Boolean = false
)

/**
 * Reads sleep sessions that another app (the watch app, or Samsung Health) wrote into
 * Health Connect. Sakina only reads; it never writes anything back into Health Connect.
 */
object HealthConnectSleep {

    enum class Availability { AVAILABLE, NEEDS_UPDATE, NOT_INSTALLED, UNSUPPORTED }

    /** Health Connect itself needs Android 9 (API 28) or newer. */
    fun isSupported(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P

    val permissions: Set<String> = setOf(
        HealthPermission.getReadPermission(SleepSessionRecord::class)
    )

    fun availability(context: Context): Availability {
        if (!isSupported()) return Availability.UNSUPPORTED
        return when (HealthConnectClient.getSdkStatus(context)) {
            HealthConnectClient.SDK_AVAILABLE -> Availability.AVAILABLE
            HealthConnectClient.SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED -> Availability.NEEDS_UPDATE
            else -> Availability.NOT_INSTALLED
        }
    }

    /** The contract Health Connect wants us to launch so the system shows its own consent screen. */
    fun permissionContract(): ActivityResultContract<Set<String>, Set<String>> =
        PermissionController.createRequestPermissionResultContract()

    suspend fun hasPermission(context: Context): Boolean = runCatching {
        val client = HealthConnectClient.getOrCreate(context)
        client.permissionController.getGrantedPermissions().containsAll(permissions)
    }.getOrDefault(false)

    suspend fun readSessions(context: Context, days: Int): List<HealthSleepSession> {
        if (availability(context) != Availability.AVAILABLE) return emptyList()
        val client = HealthConnectClient.getOrCreate(context)
        val end = Instant.now()
        val start = end.minus(days.toLong(), ChronoUnit.DAYS)
        val response = client.readRecords(
            ReadRecordsRequest(
                SleepSessionRecord::class,
                TimeRangeFilter.between(start, end)
            )
        )
        return response.records.map { record ->
            val awakeStages = record.stages.filter { it.stage == SleepSessionRecord.STAGE_TYPE_AWAKE }
            val awakeMinutes = awakeStages.sumOf { stage ->
                val millis = stage.endTime.toEpochMilli() - stage.startTime.toEpochMilli()
                (millis / 60_000L).toInt().coerceAtLeast(0)
            }
            HealthSleepSession(
                startMillis = record.startTime.toEpochMilli(),
                endMillis = record.endTime.toEpochMilli(),
                title = record.title,
                awakeMinutes = awakeMinutes,
                awakeCount = awakeStages.size
            )
        }.sortedByDescending { it.startMillis }
    }
}

/** Turns watch nights into Sakina sleep entries, skipping ones that are already logged. */
object HealthSleepImporter {

    suspend fun import(context: Context, days: Int = 14): HealthSleepImportResult {
        val sessions = runCatching { HealthConnectSleep.readSessions(context, days) }
            .getOrElse { return HealthSleepImportResult(failed = true) }
        if (sessions.isEmpty()) return HealthSleepImportResult()

        val dao = SakinaDatabase.getInstance(context).sakinaDao()
        val existing = runCatching { dao.getAllSleepOnce().map { "${it.dateIso}|${it.bedTime}" }.toSet() }
            .getOrDefault(emptySet())

        var added = 0
        var skipped = 0
        sessions.forEach { session ->
            val bed = SleepAudioStore.timeOfDay(session.startMillis)
            val wake = SleepAudioStore.timeOfDay(session.endMillis)
            val dateIso = SakinaRepository.todayIso(session.endMillis)
            if ("$dateIso|$bed" in existing) {
                skipped++
                return@forEach
            }
            val totalMinutes = ((session.endMillis - session.startMillis) / 60_000L).toInt().coerceAtLeast(0)
            val sleepMinutes = (totalMinutes - session.awakeMinutes).coerceAtLeast(0)
            val entry = SleepEntry(
                dateIso = dateIso,
                timestamp = session.startMillis,
                bedTime = bed,
                wakeTime = wake,
                durationHours = ((sleepMinutes / 60f) * 10f).toInt() / 10f,
                awakenings = session.awakeCount.coerceAtMost(20),
                quality = qualityFor(sleepMinutes, totalMinutes, session.awakeCount),
                hadCaffeine = false,
                usedPhone = false
            )
            val saved = runCatching { dao.insertSleep(entry) }.isSuccess
            if (saved) added++ else skipped++
        }
        return HealthSleepImportResult(added = added, skipped = skipped)
    }

    private fun qualityFor(sleepMinutes: Int, totalMinutes: Int, awakeCount: Int): Int {
        val ratio = if (totalMinutes <= 0) 1f else sleepMinutes.toFloat() / totalMinutes
        var score = 5
        if (awakeCount >= 2) score -= 1
        if (awakeCount >= 5) score -= 1
        if (ratio < 0.85f) score -= 1
        if (ratio < 0.70f) score -= 1
        return score.coerceIn(1, 5)
    }
}
