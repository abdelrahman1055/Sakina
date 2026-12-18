package com.example.reminders

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.MedicationDose
import com.example.data.SakinaDatabase
import com.example.data.SakinaRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Handles «خدته» / «مخدتوش» straight from the medication reminder, so he never has to open the app
 * in the moment. The dose is written to the same log the سجل الدوا screen reads.
 */
class MedicationActionReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_TAKEN = "com.example.reminders.MED_TAKEN"
        const val ACTION_SKIPPED = "com.example.reminders.MED_SKIPPED"
        const val EXTRA_TIME_LABEL = "time_label"
        const val EXTRA_NOTIF_ID = "notif_id"
        const val EXTRA_TAKEN = "taken"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != ACTION_TAKEN && action != ACTION_SKIPPED) return
        val taken = action == ACTION_TAKEN
        val timeLabel = intent.getStringExtra(EXTRA_TIME_LABEL) ?: return
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, -1)

        val pending = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            runCatching {
                SakinaDatabase.getInstance(appContext).sakinaDao().insertMedicationDose(
                    MedicationDose(
                        dateIso = SakinaRepository.todayIso(),
                        timeLabel = timeLabel,
                        taken = taken
                    )
                )
            }
            if (notifId >= 0) {
                runCatching {
                    val nm = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                    nm.cancel(notifId)
                }
            }
            runCatching { pending.finish() }
        }
    }
}

/** Notification action labels, following the app language like the rest of the reminders. */
internal object MedicationNotificationText {
    private fun en(lang: String) = lang.equals("en", ignoreCase = true)

    fun taken(lang: String) = if (en(lang)) "Took it" else "خدته"
    fun skipped(lang: String) = if (en(lang)) "Missed it" else "مخدتوش"
    fun askTitle(lang: String) = if (en(lang)) "Time for your medication" else "وقت الدوا"
    fun askBody(lang: String, time: String) = if (en(lang)) {
        "Your $time dose. Mark it here and it goes straight into your log."
    } else {
        "جرعة الساعة $time. علّم عليها من هنا وهتتسجل في سجل الدوا على طول."
    }
}
