package com.xiaoban.app.worker

import android.Manifest
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.xiaoban.app.MainActivity
import com.xiaoban.app.data.local.dao.UserProfileDao
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

@HiltWorker
class DailyGreetingWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val userProfileDao: UserProfileDao,
    private val prefs: SharedPreferences
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        try {
            val today = LocalDate.now().format(DateTimeFormatter.ofPattern("MM-dd"))
            val profile = userProfileDao.getUserProfileById("default_user")
            if (profile == null) return Result.success()

            var matchedTitle = ""
            var matchedBody = ""
            var matchedAnniversaryName: String? = null

            // 检查生日
            if (profile.birthday == today) {
                matchedTitle = BIRTHDAY_TITLES[((today.hashCode() and Int.MAX_VALUE) % BIRTHDAY_TITLES.size)]
                matchedBody = BIRTHDAY_BODIES[((today.hashCode() and Int.MAX_VALUE) % BIRTHDAY_BODIES.size)]
            }
            // 检查纪念日
            else {
                matchedAnniversaryName = anniversaryNameForToday(
                    profile.anniversaryDate,
                    profile.anniversaryName,
                    today
                )
                if (matchedAnniversaryName != null) {
                    matchedTitle = ANNIVERSARY_TITLES[((today.hashCode() and Int.MAX_VALUE) % ANNIVERSARY_TITLES.size)]
                    matchedBody = ANNIVERSARY_BODIES[((today.hashCode() and Int.MAX_VALUE) % ANNIVERSARY_BODIES.size)]
                }
            }

            if (matchedTitle.isNotEmpty()) {
                val dedupeKey = "$today|$matchedTitle|${matchedAnniversaryName.orEmpty()}"
                if (prefs.getString(KEY_LAST_GREETING, "") == dedupeKey) {
                    return Result.success()
                }

                sendNotification(
                    title = matchedTitle,
                    body = if (matchedAnniversaryName != null)
                        "$matchedAnniversaryName！$matchedBody"
                    else matchedBody
                )
                prefs.edit().putString(KEY_LAST_GREETING, dedupeKey).apply()
                Log.i(TAG, "Special day notification sent: $matchedTitle")
            }

            return Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Daily greeting check failed", e)
            return Result.retry()
        }
    }

    private fun anniversaryNameForToday(
        datesText: String?,
        namesText: String?,
        today: String
    ): String? {
        val dates = datesText.orEmpty().split("|").map { it.trim() }
        val names = namesText.orEmpty().split("|").map { it.trim() }
        val index = dates.indexOfFirst { it == today }
        if (index < 0) return null
        return names.getOrNull(index).orEmpty().ifBlank { "纪念日" }
    }

    private fun sendNotification(title: String, body: String) {
        if (ContextCompat.checkSelfPermission(
                applicationContext, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        private const val TAG = "DailyGreetingWorker"
        private const val WORK_NAME = "daily_greeting_check"
        private const val CHANNEL_ID = "xiaoban_greeting"
        private const val NOTIFICATION_ID = 2001
        private const val KEY_LAST_GREETING = "last_special_greeting"

        private val BIRTHDAY_TITLES = listOf(
            "生日快乐", "今天是个特别的日子", "愿你被世界温柔以待"
        )
        private val BIRTHDAY_BODIES = listOf(
            "小伴记得今天是你的生日！新的一岁，愿你每天都有好心情，小伴会一直在这里陪着你。",
            "生日快乐！你值得所有的美好。今天也给自己放个假吧，小伴帮你看着。",
            "听说今天是你的生日！小伴想对你说：你很好，你值得被爱，你值得所有的温柔。"
        )
        private val ANNIVERSARY_TITLES = listOf(
            "纪念日快乐", "今天值得纪念", "特别的日子"
        )
        private val ANNIVERSARY_BODIES = listOf(
            "小伴记得今天是个值得纪念的日子。时光会记住所有美好的瞬间，小伴也会。",
            "今天是个特别的日子，小伴想提醒你：每一个值得纪念的今天，都是过去努力的证明。",
            "纪念日快乐！愿你记得每一个让今天变得特别的人与事，包括你自己。"
        )

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<DailyGreetingWorker>(
                24, TimeUnit.HOURS
            ).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}
