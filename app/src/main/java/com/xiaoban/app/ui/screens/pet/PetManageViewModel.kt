package com.xiaoban.app.ui.screens.pet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoban.app.domain.model.PetInfo
import com.xiaoban.app.domain.repository.IPetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * 宠物管理页 ViewModel
 *
 * 管理宠物信息查看、放弃领养和更换宠物等操作。
 */
@HiltViewModel
class PetManageViewModel @Inject constructor(
    private val petRepository: IPetRepository
) : ViewModel() {

    /**
     * 当前宠物信息
     */
    val pet: StateFlow<PetInfo?> = petRepository.getPet()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _resultMessage = MutableStateFlow<String?>(null)
    val resultMessage: StateFlow<String?> = _resultMessage.asStateFlow()

    /**
     * 放弃当前宠物
     */
    fun abandonPet() {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null
                petRepository.abandonPet()
                _resultMessage.value = "已和伙伴告别，你可以领养新的小伙伴了"
            } catch (e: Exception) {
                _error.value = "操作失败: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    /**
     * 领养新宠物
     */
    fun adoptPet(species: String, name: String, personality: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null
                petRepository.adoptPet(species, name, personality)
                _resultMessage.value = "领养成功！$name 将陪伴你每一天"
            } catch (e: Exception) {
                _error.value = "领养失败: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun dismissError() {
        _error.value = null
    }

    fun dismissResult() {
        _resultMessage.value = null
    }

    companion object {
        /** 宠物种类中文名 */
        fun speciesName(species: String): String = when (species) {
            "cat" -> "小橘猫"
            "dog" -> "小柴犬"
            "rabbit" -> "小兔子"
            "hamster" -> "小仓鼠"
            "cactus" -> "小仙人掌"
            "plant" -> "小绿萝"
            else -> species
        }

        /** 成长阶段名称 */
        fun growthStage(level: Int): String = when {
            level in 1..5 -> "幼崽期"
            level in 6..15 -> "成长期"
            level in 16..25 -> "成熟期"
            level in 26..30 -> "伙伴期"
            else -> "未知"
        }
    }
}
