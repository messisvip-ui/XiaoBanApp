package com.xiaoban.app.worker

import android.app.PendingIntent
import android.content.SharedPreferences
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.xiaoban.app.MainActivity
import com.xiaoban.app.R
import com.xiaoban.app.XiaoBanApplication
import com.xiaoban.app.domain.repository.IPetRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

/**
 * 宠物关怀提醒 Worker
 *
 * 使用 WorkManager 定期（40-60 分钟）触发，检查宠物状态并发送通知提醒用户
 * 执行关怀行为（喝水、运动、护眼等）。
 *
 * 通知内容会根据宠物的当前状态智能选择提醒类型：
 * - 饱食度 < 40 → 提醒喂食/喝水
 * - 精力 < 30 → 提醒休息
 * - 心情 sad → 提醒去树洞聊聊
 * - 默认 → 随机提醒一种关怀行为
 */
@HiltWorker
class PetReminderWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val petRepository: IPetRepository,
    private val prefs: SharedPreferences
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            if (!prefs.getBoolean(PetReminderScheduler.KEY_REMINDER_ENABLED, true)) {
                return Result.success()
            }

            val pet = petRepository.getPet().first()

            // 如果没有领养宠物，不发通知
            if (pet == null) {
                return Result.success()
            }

            // 根据宠物状态选择提醒内容
            val reminder = selectReminder(pet.mood, pet.hunger, pet.energy)

            // 发送通知
            sendNotification(
                title = "${pet.name} 想你了",
                body = reminder.body,
                careType = reminder.careType
            )

            Result.success()
        } catch (e: Exception) {
            // 出错时重试
            Result.retry()
        }
    }

    /**
     * 根据宠物状态智能选择提醒内容
     */
    private fun selectReminder(mood: String, hunger: Int, energy: Int): ReminderContent {
        return when {
            hunger < 40 -> ReminderContent(
                body = "小伙伴有点渴了，给它喝杯水吧 💧",
                careType = "water"
            )
            energy < 30 -> ReminderContent(
                body = "小伙伴看起来有点累了，让它休息一下吧 😴",
                careType = "sleep"
            )
            mood == "sad" -> ReminderContent(
                body = "小伙伴心情不太好，去树洞和它聊聊吧 💬",
                careType = "chat"
            )
            else -> {
                // 随机选择一种关怀行为
                val randomReminders = listOf(
                    ReminderContent("起来活动活动吧，小伙伴也想动动腿 🚶", "walk"),
                    ReminderContent("看了好久屏幕了，让眼睛休息一下吧 👀", "eye_rest"),
                    ReminderContent("做个深呼吸，放松一下 🧘", "breathe"),
                    ReminderContent("笑一笑，小伙伴也想看你开心 😊", "smile"),
                    ReminderContent("小伙伴提醒你喝杯水 💧", "water"),
                    ReminderContent("站起来走动走动，活动一下筋骨 🏃", "exercise")
                )
                randomReminders.random()
            }
        }
    }

    /**
     * 发送通知
     */
    private fun sendNotification(title: String, body: String, careType: String) {
        // 点击通知跳转到 App
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, XiaoBanApplication.CHANNEL_PET_REMINDER)
            .setSmallIcon(R.drawable.ic_notification_paw)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(
                NOTIFICATION_ID_BASE + careType.hashCode() % 100,
                notification
            )
        } catch (e: SecurityException) {
            // 没有通知权限时静默失败
            // Phase B 后期：在 UI 中引导用户授权通知权限
        }
    }

    private data class ReminderContent(
        val body: String,
        val careType: String
    )

    companion object {
        const val WORK_NAME = "pet_reminder_periodic"
        private const val NOTIFICATION_ID_BASE = 1000
    }
}
