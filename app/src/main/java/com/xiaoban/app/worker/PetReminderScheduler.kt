package com.xiaoban.app.worker

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.xiaoban.app.XiaoBanApplication
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 宠物提醒调度器。
 *
 * 统一管理 WorkManager 定期提醒的注册、取消和开关持久化。
 */
@Singleton
class PetReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val prefs: SharedPreferences
) {

    fun isEnabled(): Boolean {
        return prefs.getBoolean(KEY_REMINDER_ENABLED, true)
    }

    fun setEnabled(enabled: Boolean) {
        prefs.edit()
            .putBoolean(KEY_REMINDER_ENABLED, enabled)
            .apply()

        if (enabled) {
            schedule()
        } else {
            cancel()
        }
    }

    fun applyReminderSetting() {
        if (isEnabled()) {
            schedule()
        } else {
            cancel()
        }
    }

    private fun schedule() {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        val reminderRequest = PeriodicWorkRequestBuilder<PetReminderWorker>(
            XiaoBanApplication.REPEAT_INTERVAL_MINUTES, TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .setInitialDelay(XiaoBanApplication.REPEAT_INTERVAL_MINUTES, TimeUnit.MINUTES)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            PetReminderWorker.WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            reminderRequest
        )

        Log.d(TAG, "宠物关怀提醒已开启：每 ${XiaoBanApplication.REPEAT_INTERVAL_MINUTES} 分钟触发")
    }

    private fun cancel() {
        WorkManager.getInstance(context).cancelUniqueWork(PetReminderWorker.WORK_NAME)
        Log.d(TAG, "宠物关怀提醒已关闭")
    }

    companion object {
        const val KEY_REMINDER_ENABLED = "pet_reminder_enabled"
        private const val TAG = "PetReminderScheduler"
    }
}
