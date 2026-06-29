package com.xiaoban.app.worker

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.xiaoban.app.MainActivity
import com.xiaoban.app.R
import com.xiaoban.app.XiaoBanApplication

/**
 * 接收 AlarmManager 触发的关怀提醒。
 */
class PetReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val scheduler = PetReminderScheduler.create(context)

        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> {
                scheduler.applyReminderSetting()
            }

            PetReminderScheduler.ACTION_PET_REMINDER_ALARM -> {
                if (!scheduler.isEnabled()) return
                val reminderType = scheduler.nextReminderType()
                sendNotification(context, reminderType.label, reminderType.notificationBody)
                scheduler.scheduleNext()
            }
        }
    }

    private fun sendNotification(context: Context, label: String, body: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_OPEN_APP,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, XiaoBanApplication.CHANNEL_PET_REMINDER)
            .setSmallIcon(R.drawable.ic_notification_paw)
            .setContentTitle("小伴提醒你：$label")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }

    companion object {
        private const val REQUEST_CODE_OPEN_APP = 2401
        private const val NOTIFICATION_ID = 2402
    }
}
