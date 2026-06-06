package com.xiaoban.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import com.xiaoban.app.domain.model.CareReminderType
import com.xiaoban.app.worker.PetReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/**
 * 提醒设置 ViewModel。
 */
@HiltViewModel
class ReminderSettingsViewModel @Inject constructor(
    private val reminderScheduler: PetReminderScheduler
) : ViewModel() {

    data class ReminderSettingsUiState(
        val reminderEnabled: Boolean = true,
        val selectedTypes: List<CareReminderType> = CareReminderType.defaultTypes,
        val startHour: Int = 9,
        val endHour: Int = 21,
        val intervalMinutes: Int = 60,
        val nextReminderText: String = "未安排",
        val message: String? = null
    ) {
        val timeWindowText: String
            get() = "%02d:00 - %02d:00".format(startHour, endHour)
    }

    private val _uiState = MutableStateFlow(loadState())
    val uiState: StateFlow<ReminderSettingsUiState> = _uiState.asStateFlow()

    fun setReminderEnabled(enabled: Boolean) {
        reminderScheduler.setEnabled(enabled)
        refresh(
            message = if (enabled) {
                "关怀提醒已开启"
            } else {
                "关怀提醒已关闭"
            }
        )
    }

    fun toggleReminderType(type: CareReminderType) {
        val current = _uiState.value.selectedTypes
        val next = if (current.any { it.id == type.id }) {
            current.filterNot { it.id == type.id }
        } else {
            current + type
        }

        if (next.isEmpty()) {
            _uiState.value = _uiState.value.copy(message = "至少保留一种提醒")
            return
        }

        reminderScheduler.setSelectedTypes(next)
        refresh(message = "提醒类型已更新")
    }

    fun changeStartHour(delta: Int) {
        reminderScheduler.setStartHour(_uiState.value.startHour + delta)
        refresh(message = "提醒时段已更新")
    }

    fun changeEndHour(delta: Int) {
        reminderScheduler.setEndHour(_uiState.value.endHour + delta)
        refresh(message = "提醒时段已更新")
    }

    fun changeInterval(deltaMinutes: Int) {
        reminderScheduler.setIntervalMinutes(_uiState.value.intervalMinutes + deltaMinutes)
        refresh(message = "提醒间隔已更新")
    }

    fun refresh(message: String? = null) {
        _uiState.value = loadState(message)
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }

    private fun loadState(message: String? = null): ReminderSettingsUiState {
        val settings = reminderScheduler.settings()
        return ReminderSettingsUiState(
            reminderEnabled = settings.enabled,
            selectedTypes = settings.selectedTypes,
            startHour = settings.startHour,
            endHour = settings.endHour,
            intervalMinutes = settings.intervalMinutes,
            nextReminderText = PetReminderScheduler.formatNextReminderText(settings.nextReminderAt),
            message = message
        )
    }
}
