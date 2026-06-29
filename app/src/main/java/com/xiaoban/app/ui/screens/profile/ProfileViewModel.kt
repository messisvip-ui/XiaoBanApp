package com.xiaoban.app.ui.screens.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoban.app.domain.model.UserProfileInfo
import com.xiaoban.app.domain.repository.IUserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 个人资料 ViewModel
 *
 * 管理教师个人信息的查看和编辑。
 */
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: IUserRepository
) : ViewModel() {

    val profile: StateFlow<UserProfileInfo?> = userRepository.getUserProfile()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _saveResult = MutableStateFlow<String?>(null)
    val saveResult: StateFlow<String?> = _saveResult.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun saveProfile(
        name: String,
        subject: String?,
        grade: String?,
        teachingYears: Int?,
        schoolType: String?,
        stressSource: String?,
        personalityType: String?,
        preferredCommunication: String?,
        birthday: String?,
        location: String?,
        ethnicity: String?,
        anniversaryDate: String?,
        anniversaryName: String?,
        avatarUri: String? = null
    ) {
        viewModelScope.launch {
            try {
                _isSaving.value = true
                _error.value = null
                userRepository.updateUserProfile(
                    name = name.ifBlank { "老师" },
                    subject = subject?.ifBlank { null },
                    grade = grade?.ifBlank { null },
                    teachingYears = teachingYears,
                    schoolType = schoolType?.ifBlank { null },
                    stressSource = stressSource?.ifBlank { null },
                    personalityType = personalityType?.ifBlank { null },
                    preferredCommunication = preferredCommunication?.ifBlank { null },
                    birthday = birthday?.ifBlank { null },
                    location = location?.ifBlank { null },
                    ethnicity = ethnicity?.ifBlank { null },
                    anniversaryDate = anniversaryDate?.ifBlank { null },
                    anniversaryName = anniversaryName?.ifBlank { null },
                    avatarUri = avatarUri?.ifBlank { null }
                )
                _saveResult.value = "保存成功"
            } catch (e: Exception) {
                _error.value = "保存失败: ${e.message}"
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun dismissSaveResult() { _saveResult.value = null }
    fun dismissError() { _error.value = null }
}
