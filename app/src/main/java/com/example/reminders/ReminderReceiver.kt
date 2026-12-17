package com.example.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.SakinaDatabase
import com.example.data.SakinaRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val id = intent.getIntExtra("notif_id", 100)
        if (id == ReminderScheduler.TYPE_ACTIVATION || id == ReminderScheduler.TYPE_GRATITUDE) {
            // These two greet the user with something personal, so the text is read from the database.
            val pending = goAsync()
            val appContext = context.applicationContext
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                val personal = runCatching {
                    personalBody(appContext, id, intent.getStringExtra("lang") ?: "ar")
                }.getOrNull()
                runCatching { post(appContext, intent, personal) }
                runCatching { pending.finish() }
            }
            return
        }

        post(context, intent, null)
    }

    private suspend fun personalBody(context: Context, typeId: Int, langCode: String): String? {
        val dao = SakinaDatabase.getInstance(context).sakinaDao()
        val ar = langCode != "en"
        return if (typeId == ReminderScheduler.TYPE_ACTIVATION) {
            val today = SakinaRepository.todayIso()
            val pendingTasks = dao.getAllTasksOnce().filter { it.lastCompletedDateIso != today }
            val pick = pendingTasks.randomOrNull()?.title
            when {
                pick == null -> if (ar) "خطوة واحدة صغيرة النهارده كفاية." else "One small step today is enough."
                ar -> "خطوة النهارده: $pick"
                else -> "Today's step: $pick"
            }
        } else {
            val lines = dao.getAllGratitudeOnce()
                .flatMap { listOf(it.item1, it.item2, it.item3) }
                .filter { it.isNotBlank() }
            val pick = lines.randomOrNull()
            when {
                pick == null -> if (ar) {
                    "اكتب حاجة حلوة واحدة من يومك."
                } else {
                    "Write one good thing from your day."
                }
                ar -> "فكّرك بحاجة كتبتها قبل كده: $pick"
                else -> "A good thing you wrote before: $pick"
            }
        }
    }

    private fun post(context: Context, intent: Intent, extraBody: String?) {
        val id = intent.getIntExtra("notif_id", 100)
        val appTitle = context.getString(R.string.app_name)
        val title = intent.getStringExtra("title") ?: appTitle
        val body = extraBody ?: intent.getStringExtra("body") ?: ""
        val privacyMode = intent.getBooleanExtra("privacy_mode", false)

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "sakina_gentle_reminders"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                channelId,
                context.getString(R.string.channel_reminders_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.channel_reminders_desc)
            }
            nm.createNotificationChannel(ch)
        }

        val openPi = PendingIntent.getActivity(
            context,
            id,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val publicVersion = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_sakina)
            .setContentTitle(appTitle)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_sakina)
            .setContentTitle(title)
            .setContentText(if (privacyMode) "" else body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(if (privacyMode) "" else body))
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .setContentIntent(openPi)
            .setVisibility(
                if (privacyMode) NotificationCompat.VISIBILITY_PRIVATE
                else NotificationCompat.VISIBILITY_PUBLIC
            )
            .setPublicVersion(publicVersion)

        nm.notify(id, builder.build())
    }
}
