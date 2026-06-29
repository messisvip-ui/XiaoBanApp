package com.xiaoban.app.worker

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import android.util.Log
import androidx.work.WorkManager
import com.xiaoban.app.MainActivity
import com.xiaoban.app.domain.model.CareReminderType
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 宠物提醒调度器。
 *
 * 使用 AlarmManager 安排下一次关怀提醒，触发后由 BroadcastReceiver 继续安排下一次。
 */
@Singleton
class PetReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val prefs: SharedPreferences
) {

    data class ReminderSettings(
        val enabled: Boolean,
        val selectedTypes: List<CareReminderType>,
        val startHour: Int,
        val endHour: Int,
        val intervalMinutes: Int,
        val nextReminderAt: Long
    ) {
        val timeWindowText: String
            get() = "${hourText(startHour)} - ${hourText(endHour)}"

        val intervalText: String
            get() = "$intervalMinutes 分钟"

        companion object {
            private fun hourText(hour: Int): String = "%02d:00".format(hour)
        }
    }

    fun settings(): ReminderSettings {
        return ReminderSettings(
            enabled = isEnabled(),
            selectedTypes = selectedTypes(),
            startHour = startHour(),
            endHour = endHour(),
            intervalMinutes = intervalMinutes(),
            nextReminderAt = prefs.getLong(KEY_NEXT_REMINDER_AT, 0L)
        )
    }

    fun isEnabled(): Boolean = prefs.getBoolean(KEY_REMINDER_ENABLED, true)

    fun setEnabled(enabled: Boolean) {
        prefs.edit()
            .putBoolean(KEY_REMINDER_ENABLED, enabled)
            .apply()

        if (enabled) {
            scheduleNext()
        } else {
            cancel()
        }
    }

    fun setSelectedTypes(types: List<CareReminderType>) {
        prefs.edit()
            .putString(KEY_SELECTED_TYPES, CareReminderType.serialize(types.ifEmpty { CareReminderType.defaultTypes }))
            .putInt(KEY_NEXT_TYPE_INDEX, 0)
            .apply()
        applyReminderSetting()
    }

    fun setStartHour(hour: Int) {
        val safeStart = hour.coerceIn(MIN_START_HOUR, MAX_START_HOUR)
        val safeEnd = endHour().coerceAtLeast(safeStart + 1)
        prefs.edit()
            .putInt(KEY_START_HOUR, safeStart)
            .putInt(KEY_END_HOUR, safeEnd.coerceIn(MIN_END_HOUR, MAX_END_HOUR))
            .apply()
        applyReminderSetting()
    }

    fun setEndHour(hour: Int) {
        val safeEnd = hour.coerceIn(MIN_END_HOUR, MAX_END_HOUR)
        val safeStart = startHour().coerceAtMost(safeEnd - 1)
        prefs.edit()
            .putInt(KEY_START_HOUR, safeStart.coerceIn(MIN_START_HOUR, MAX_START_HOUR))
            .putInt(KEY_END_HOUR, safeEnd)
            .apply()
        applyReminderSetting()
    }

    fun setIntervalMinutes(minutes: Int) {
        prefs.edit()
            .putInt(KEY_INTERVAL_MINUTES, minutes.coerceIn(MIN_INTERVAL_MINUTES, MAX_INTERVAL_MINUTES))
            .apply()
        applyReminderSetting()
    }

    fun applyReminderSetting() {
        cancelLegacyWork()
        if (isEnabled()) {
            scheduleNext()
        } else {
            cancel()
        }
    }

    fun scheduleNext(anchorTimeMillis: Long = System.currentTimeMillis()) {
        if (!isEnabled()) return

        val triggerAt = calculateNextReminderTime(anchorTimeMillis)
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val pendingIntent = alarmPendingIntent(context, PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        val showIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_SHOW_APP,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (canScheduleExactAlarm(alarmManager)) {
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(triggerAt, showIntent),
                    pendingIntent
                )
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
            }
        } catch (e: SecurityException) {
            Log.w(TAG, "缺少精确闹钟权限，已降级为普通提醒", e)
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }

        prefs.edit()
            .putLong(KEY_NEXT_REMINDER_AT, triggerAt)
            .apply()

        Log.d(TAG, "下一次宠物关怀提醒已安排：$triggerAt")
    }

    fun cancel() {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        alarmPendingIntent(context, PendingIntent.FLAG_NO_CREATE)?.let { pendingIntent ->
            alarmManager.cancel(pendingIntent)
        }
        cancelLegacyWork()
        prefs.edit()
            .putLong(KEY_NEXT_REMINDER_AT, 0L)
            .apply()
        Log.d(TAG, "宠物关怀提醒已关闭")
    }

    fun nextReminderType(): CareReminderType {
        val types = selectedTypes()
        val index = prefs.getInt(KEY_NEXT_TYPE_INDEX, 0).floorMod(types.size)
        prefs.edit()
            .putInt(KEY_NEXT_TYPE_INDEX, (index + 1).floorMod(types.size))
            .apply()
        return types[index]
    }

    private fun selectedTypes(): List<CareReminderType> {
        return CareReminderType.parseIds(prefs.getString(KEY_SELECTED_TYPES, null))
    }

    private fun startHour(): Int {
        return prefs.getInt(KEY_START_HOUR, DEFAULT_START_HOUR).coerceIn(MIN_START_HOUR, MAX_START_HOUR)
    }

    private fun endHour(): Int {
        return prefs.getInt(KEY_END_HOUR, DEFAULT_END_HOUR).coerceIn(MIN_END_HOUR, MAX_END_HOUR)
    }

    private fun intervalMinutes(): Int {
        return prefs.getInt(KEY_INTERVAL_MINUTES, DEFAULT_INTERVAL_MINUTES)
            .coerceIn(MIN_INTERVAL_MINUTES, MAX_INTERVAL_MINUTES)
    }

    private fun calculateNextReminderTime(anchorTimeMillis: Long): Long {
        val zone = ZoneId.systemDefault()
        val now = Instant.ofEpochMilli(anchorTimeMillis).atZone(zone).toLocalDateTime()
        val today = now.toLocalDate()
        val candidate = now.plusMinutes(intervalMinutes().toLong())

        val todayStart = atHour(today, startHour(), zone)
        val todayEnd = atHour(today, endHour(), zone)
        val tomorrowStart = atHour(today.plusDays(1), startHour(), zone)

        return when {
            now.isBefore(todayStart) -> todayStart.atZone(zone).toInstant().toEpochMilli()
            candidate.isBefore(todayEnd) -> candidate.atZone(zone).toInstant().toEpochMilli()
            else -> tomorrowStart.atZone(zone).toInstant().toEpochMilli()
        }
    }

    private fun atHour(date: LocalDate, hour: Int, zone: ZoneId) =
        date.atStartOfDay(zone).toLocalDateTime().withHour(hour).withMinute(0).withSecond(0).withNano(0)

    private fun cancelLegacyWork() {
        WorkManager.getInstance(context).cancelUniqueWork(PetReminderWorker.WORK_NAME)
    }

    private fun canScheduleExactAlarm(alarmManager: AlarmManager): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
    }

    private fun Int.floorMod(modulus: Int): Int {
        return ((this % modulus) + modulus) % modulus
    }

    companion object {
        const val KEY_REMINDER_ENABLED = "pet_reminder_enabled"
        const val KEY_SELECTED_TYPES = "pet_reminder_selected_types"
        const val KEY_START_HOUR = "pet_reminder_start_hour"
        const val KEY_END_HOUR = "pet_reminder_end_hour"
        const val KEY_INTERVAL_MINUTES = "pet_reminder_interval_minutes"
        const val KEY_NEXT_REMINDER_AT = "pet_reminder_next_at"
        const val KEY_NEXT_TYPE_INDEX = "pet_reminder_next_type_index"

        const val ACTION_PET_REMINDER_ALARM = "com.xiaoban.app.action.PET_REMINDER_ALARM"

        private const val DEFAULT_START_HOUR = 9
        private const val DEFAULT_END_HOUR = 21
        private const val DEFAULT_INTERVAL_MINUTES = 60
        private const val MIN_INTERVAL_MINUTES = 30
        private const val MAX_INTERVAL_MINUTES = 180
        private const val MIN_START_HOUR = 0
        private const val MAX_START_HOUR = 22
        private const val MIN_END_HOUR = 1
        private const val MAX_END_HOUR = 23
        private const val REQUEST_CODE_ALARM = 2310
        private const val REQUEST_CODE_SHOW_APP = 2311
        private const val TAG = "PetReminderScheduler"

        fun create(context: Context): PetReminderScheduler {
            val appContext = context.applicationContext
            val prefs = appContext.getSharedPreferences("xiaoban_prefs", Context.MODE_PRIVATE)
            return PetReminderScheduler(appContext, prefs)
        }

        fun formatNextReminderText(timestamp: Long): String {
            if (timestamp <= 0L) return "未安排"
            val now = System.currentTimeMillis()
            val minutes = Duration.between(
                Instant.ofEpochMilli(now),
                Instant.ofEpochMilli(timestamp)
            ).toMinutes().coerceAtLeast(0)
            return if (minutes < 60) {
                "约 $minutes 分钟后"
            } else {
                val hours = minutes / 60
                val restMinutes = minutes % 60
                if (restMinutes == 0L) "约 $hours 小时后" else "约 $hours 小时 $restMinutes 分钟后"
            }
        }

        private fun alarmPendingIntent(context: Context, flags: Int): PendingIntent? {
            val intent = Intent(context, PetReminderReceiver::class.java).apply {
                action = ACTION_PET_REMINDER_ALARM
            }
            return PendingIntent.getBroadcast(
                context,
                REQUEST_CODE_ALARM,
                intent,
                flags or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
