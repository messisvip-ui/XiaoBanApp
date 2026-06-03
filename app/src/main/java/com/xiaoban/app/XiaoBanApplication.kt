package com.xiaoban.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.util.Log
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.xiaoban.app.worker.PetReminderWorker
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * 小伴 App 入口类
 *
 * - @HiltAndroidApp 触发 Hilt 代码生成
 * - 在 onCreate 中初始化通知渠道
 * - 配置 WorkManager 使用 HiltWorkerFactory
 * - 注册宠物关怀定期提醒
 */
@HiltAndroidApp
class XiaoBanApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        schedulePetReminder()
    }

    /**
     * WorkManager 自定义配置
     *
     * 使用 HiltWorkerFactory 让 WorkManager 能通过 Hilt 注入 Worker 依赖。
     */
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    /**
     * 创建通知渠道（Android 8.0+ 必须）
     */
    private fun createNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java)

        // 宠物提醒通知渠道
        val reminderChannel = NotificationChannel(
            CHANNEL_PET_REMINDER,
            "宠物提醒",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "小伙伴的喝水、运动、休息等提醒通知"
            enableVibration(true)
        }

        // 树洞消息通知渠道（离线同步完成等）
        val chatChannel = NotificationChannel(
            CHANNEL_CHAT_SYNC,
            "树洞消息",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "离线消息同步完成等通知"
        }

        manager.createNotificationChannel(reminderChannel)
        manager.createNotificationChannel(chatChannel)
    }

    /**
     * 注册宠物关怀定期提醒
     *
     * 使用 PeriodicWorkRequest，间隔 50 分钟（在 40-60 分钟范围内）。
     * WorkManager 会受 Doze 模式影响，实际触发时间可能有偏差，
     * 但对于关怀提醒来说精度足够。
     *
     * 使用 KEEP 策略：如果已存在同名任务，不重复创建。
     */
    private fun schedulePetReminder() {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true) // 电量低时不触发
            .build()

        val reminderRequest = PeriodicWorkRequestBuilder<PetReminderWorker>(
            REPEAT_INTERVAL_MINUTES, TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .setInitialDelay(REPEAT_INTERVAL_MINUTES, TimeUnit.MINUTES) // 首次延迟一个周期
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            PetReminderWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            reminderRequest
        )

        Log.d(TAG, "宠物关怀提醒已注册：每 ${REPEAT_INTERVAL_MINUTES} 分钟触发")
    }

    companion object {
        private const val TAG = "XiaoBanApp"
        const val CHANNEL_PET_REMINDER = "pet_reminder"
        const val CHANNEL_CHAT_SYNC = "chat_sync"

        /** 定期提醒间隔（分钟），WorkManager 最小周期为 15 分钟 */
        const val REPEAT_INTERVAL_MINUTES = 50L
    }
}
