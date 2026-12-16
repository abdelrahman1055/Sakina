package com.example.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.SettingsPreferences
import com.example.i18n.Localization
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Re-arms the gentle reminders after a reboot or an app update.
 *
 * Repeating alarms are dropped by the system when the phone restarts, so without this
 * receiver the bedtime / mood / medication reminders silently stopped working.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            "android.intent.action.QUICKBOOT_POWERON" -> Unit
            else -> return
        }

        val pending = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val settings = SettingsPreferences(appContext).settingsFlow.first()
                val strings = Localization.strings(settings.language)

                ReminderScheduler.scheduleDaily(
                    appContext,
                    ReminderScheduler.TYPE_BEDTIME,
                    settings.bedtimeReminderEnabled,
                    settings.bedtimeReminderTime,
                    strings.appName,
                    strings.remBedtime
                )
                ReminderScheduler.scheduleDaily(
                    appContext,
                    ReminderScheduler.TYPE_MOOD,
                    settings.moodReminderEnabled,
                    settings.moodReminderTime,
                    strings.appName,
                    strings.remMood
                )
                ReminderScheduler.scheduleDaily(
                    appContext,
                    ReminderScheduler.TYPE_MEDS,
                    settings.medsReminderEnabled,
                    settings.medsReminderTime,
                    strings.appName,
                    strings.remMeds
                )
            } catch (_: Throwable) {
                // Nothing useful to do at boot time; the user can re-save the reminders.
            } finally {
                runCatching { pending.finish() }
            }
        }
    }
}
