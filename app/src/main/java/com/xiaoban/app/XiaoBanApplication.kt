package com.xiaoban.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.xiaoban.app.worker.DailyGreetingWorker
import com.xiaoban.app.worker.PetReminderScheduler
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * 小伴 App 入口类
 *
 * - @HiltAndroidApp 触发 Hilt 代码生成
 * - 在 onCreate 中初始化通知渠道
 * - 配置 WorkManager 使用 HiltWorkerFactory
 * - 恢复宠物关怀闹钟式提醒
 */
@HiltAndroidApp
class XiaoBanApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var reminderScheduler: PetReminderScheduler

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        DailyGreetingWorker.schedule(this)
        reminderScheduler.applyReminderSetting()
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
            NotificationManager.IMPORTANCE_HIGH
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

        val greetingChannel = NotificationChannel(
            CHANNEL_GREETING,
            "小伴问候",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "生日、纪念日等特殊日子的主动问候"
            enableVibration(true)
        }

        manager.createNotificationChannel(reminderChannel)
        manager.createNotificationChannel(chatChannel)
        manager.createNotificationChannel(greetingChannel)
    }

    companion object {
        const val CHANNEL_PET_REMINDER = "pet_reminder_alarm"
        const val CHANNEL_CHAT_SYNC = "chat_sync"
        const val CHANNEL_GREETING = "xiaoban_greeting"

        /** 旧版 WorkManager 提醒间隔，仅用于兼容取消历史任务 */
        const val REPEAT_INTERVAL_MINUTES = 50L
    }
}
