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
 * Re-arms the gentle reminders after a reboot, app update, or clock/timezone change.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            "android.intent.action.QUICKBOOT_POWERON" -> Unit
            else -> return
        }

        val pending = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val settings = SettingsPreferences(appContext).settingsFlow.first()
                val strings = Localization.strings(settings.language)
                val priv = settings.privacyNotificationMode

                val lang = settings.language.code
                ReminderScheduler.scheduleDaily(
                    appContext,
                    ReminderScheduler.TYPE_BEDTIME,
                    settings.bedtimeReminderEnabled,
                    settings.bedtimeReminderTime,
                    strings.appName,
                    strings.remBedtime,
                    priv,
                    lang
                )
                ReminderScheduler.scheduleDaily(
                    appContext,
                    ReminderScheduler.TYPE_MOOD,
                    settings.moodReminderEnabled,
                    settings.moodReminderTime,
                    strings.appName,
                    strings.remMood,
                    priv,
                    lang
                )
                ReminderScheduler.scheduleDailyMulti(
                    appContext,
                    ReminderScheduler.TYPE_MEDS,
                    settings.medsReminderEnabled,
                    settings.medsReminderTimes,
                    strings.appName,
                    strings.remMeds,
                    priv,
                    lang
                )
                ReminderScheduler.scheduleDaily(
                    appContext,
                    ReminderScheduler.TYPE_BREATHING,
                    settings.breathingReminderEnabled,
                    settings.breathingReminderTime,
                    strings.appName,
                    strings.remBreathing,
                    priv,
                    lang
                )
                ReminderScheduler.scheduleDaily(
                    appContext,
                    ReminderScheduler.TYPE_ACTIVATION,
                    settings.activationReminderEnabled,
                    settings.activationReminderTime,
                    strings.remActivationTitle,
                    strings.remActivationBody,
                    priv,
                    lang
                )
                ReminderScheduler.scheduleDaily(
                    appContext,
                    ReminderScheduler.TYPE_GRATITUDE,
                    settings.gratitudeReminderEnabled,
                    settings.gratitudeReminderTime,
                    strings.remGratitudeTitle,
                    strings.remGratitudeBody,
                    priv,
                    lang
                )
            } catch (_: Throwable) {
                // Non-fatal; user can re-save reminders in Settings.
            } finally {
                runCatching { pending.finish() }
            }
        }
    }
}
