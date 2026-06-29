package com.xiaoban.app.ui.screens.onboarding

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoban.app.domain.repository.IPetRepository
import com.xiaoban.app.domain.repository.IUserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 首次引导 ViewModel
 *
 * 管理领养宠物和完成引导流程。
 */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val petRepository: IPetRepository,
    private val userRepository: IUserRepository
) : ViewModel() {

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun finishOnboarding(
        species: String,
        name: String,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _error.value = null

                // 领养宠物
                val personality = when (species) {
                    "cat" -> "warm_cute"
                    "dog" -> "energetic"
                    "rabbit" -> "gentle_listener"
                    "hamster" -> "curious_busy"
                    "cactus" -> "tsundere_guard"
                    "plant" -> "wise"
                    else -> "warm_cute"
                }

                petRepository.adoptPet(
                    species = species,
                    name = name,
                    personality = personality
                )

                // 标记引导已完成
                completeOnboarding()
                onComplete()
            } catch (e: Exception) {
                // 如果已有宠物则直接完成
                if (
                    e.message?.contains("already") == true ||
                    e.message?.contains("已有") == true ||
                    e.message?.contains("已经领养") == true
                ) {
                    completeOnboarding()
                    onComplete()
                } else {
                    _error.value = "出错了: ${e.message}"
                }
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun completeOnboarding() {
        // 使用 SharedPreferences 标记引导已完成
        context.getSharedPreferences("onboarding", Context.MODE_PRIVATE)
            .edit()
            .putBoolean("completed", true)
            .apply()
    }

    fun dismissError() {
        _error.value = null
    }
}
