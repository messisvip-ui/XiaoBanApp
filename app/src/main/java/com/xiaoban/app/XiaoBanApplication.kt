package com.xiaoban.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import dagger.hilt.android.HiltAndroidApp

/**
 * 小伴 App 入口类
 *
 * - @HiltAndroidApp 触发 Hilt 代码生成
 * - 在 onCreate 中初始化通知渠道
 */
@HiltAndroidApp
class XiaoBanApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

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

    companion object {
        const val CHANNEL_PET_REMINDER = "pet_reminder"
        const val CHANNEL_CHAT_SYNC = "chat_sync"
    }
}
