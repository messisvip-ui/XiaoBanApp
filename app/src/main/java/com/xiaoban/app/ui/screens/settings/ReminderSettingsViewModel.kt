package com.xiaoban.app.ui.screens.settings

import androidx.lifecycle.ViewModel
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
        val message: String? = null
    )

    private val _uiState = MutableStateFlow(
        ReminderSettingsUiState(reminderEnabled = reminderScheduler.isEnabled())
    )
    val uiState: StateFlow<ReminderSettingsUiState> = _uiState.asStateFlow()

    fun setReminderEnabled(enabled: Boolean) {
        reminderScheduler.setEnabled(enabled)
        _uiState.value = _uiState.value.copy(
            reminderEnabled = enabled,
            message = if (enabled) "宠物提醒已开启" else "宠物提醒已关闭"
        )
    }

    fun refresh() {
        _uiState.value = _uiState.value.copy(
            reminderEnabled = reminderScheduler.isEnabled()
        )
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = null)
    }
}
