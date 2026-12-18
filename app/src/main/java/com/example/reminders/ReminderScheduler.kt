package com.example.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

object ReminderScheduler {
    const val TYPE_BEDTIME = 101
    const val TYPE_MOOD = 102
    const val TYPE_MEDS = 103
    const val TYPE_BREATHING = 104
    const val TYPE_ACTIVATION = 105
    const val TYPE_GRATITUDE = 106

    /** Medication alarms use TYPE_MEDS + slot, so the user can set more than one time a day. */
    const val MAX_MEDS_TIMES = 4

    fun scheduleDaily(
        context: Context,
        typeId: Int,
        enabled: Boolean,
        timeHHmm: String,
        title: String,
        body: String,
        privacyMode: Boolean = false,
        langCode: String = "ar"
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra("notif_id", typeId)
            putExtra("title", title)
            putExtra("body", body)
            putExtra("privacy_mode", privacyMode)
            putExtra("lang", langCode)
            putExtra("time_label", timeHHmm)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            typeId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (!enabled) {
            alarmManager.cancel(pi)
            return
        }

        val parts = timeHHmm.split(":").mapNotNull { it.toIntOrNull() }
        if (parts.size != 2) return

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, parts[0].coerceIn(0, 23))
            set(Calendar.MINUTE, parts[1].coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pi
        )
    }

    /** Schedules one alarm per time, and clears the unused slots when a time is removed. */
    fun scheduleDailyMulti(
        context: Context,
        typeId: Int,
        enabled: Boolean,
        times: List<String>,
        title: String,
        body: String,
        privacyMode: Boolean = false,
        langCode: String = "ar"
    ) {
        for (slot in 0 until MAX_MEDS_TIMES) {
            val time = times.getOrNull(slot)
            scheduleDaily(
                context,
                typeId + slot,
                enabled && time != null,
                time ?: "09:00",
                title,
                body,
                privacyMode,
                langCode
            )
        }
    }
}
