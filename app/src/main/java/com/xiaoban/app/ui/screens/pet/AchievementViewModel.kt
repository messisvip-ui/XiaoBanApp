package com.xiaoban.app.ui.screens.pet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoban.app.domain.model.AchievementInfo
import com.xiaoban.app.domain.repository.IAchievementRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 成就页面 ViewModel
 *
 * 通过 [IAchievementRepository] 获取全部成就列表，
 * 按解锁状态分组展示。
 */
@HiltViewModel
class AchievementViewModel @Inject constructor(
    private val achievementRepository: IAchievementRepository
) : ViewModel() {

    data class AchievementUiState(
        val achievements: List<AchievementInfo> = emptyList(),
        val isLoading: Boolean = true
    )

    private val _state = MutableStateFlow(AchievementUiState())
    val state: StateFlow<AchievementUiState> = _state

    init {
        viewModelScope.launch {
            achievementRepository.getAchievements()
                .catch { e ->
                    _state.update { it.copy(isLoading = false) }
                }
                .collect { list ->
                    _state.update {
                        it.copy(
                            achievements = list.sortedWith(
                                compareByDescending<AchievementInfo> { it.isUnlocked }
                                    .thenByDescending { it.currentValue.toFloat() / it.targetValue.coerceAtLeast(1) }
                            ),
                            isLoading = false
                        )
                    }
                }
        }
    }
}
