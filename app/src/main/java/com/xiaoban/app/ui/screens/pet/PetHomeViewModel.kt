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
 * 宠物主页 ViewModel
 *
 * 管理宠物领养、喂养（打卡）、状态展示等核心交互逻辑。
 * 通过 Hilt 注入 IPetRepository，使用 StateFlow 驱动 UI 更新。
 */
@HiltViewModel
class PetHomeViewModel @Inject constructor(
    private val petRepository: IPetRepository
) : ViewModel() {

    // ========================================================================
    // UI State
    // ========================================================================

    /**
     * 宠物主页的 UI 状态
     */
    data class PetHomeUiState(
        val pet: PetInfo? = null,
        val isLoading: Boolean = true,
        val feedResult: FeedResult? = null,
        val error: String? = null
    )

    /**
     * 喂养结果（用于 UI 展示经验/亲密度增量动画）
     */
    data class FeedResult(
        val expGained: Int,
        val affinityGained: Int,
        val didLevelUp: Boolean,
        val newLevel: Int? = null
    )

    /**
     * 宠物状态 Flow —— 直接从 Repository 监听
     */
    val pet: StateFlow<PetInfo?> = petRepository.getPet()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _feedResult = MutableStateFlow<FeedResult?>(null)
    val feedResult: StateFlow<FeedResult?> = _feedResult.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        // 首次加载完成后取消 loading 状态
        viewModelScope.launch {
            pet.collect { petInfo ->
                if (_isLoading.value) {
                    _isLoading.value = false
                }
            }
        }
    }

    // ========================================================================
    // Actions
    // ========================================================================

    /**
     * 领养宠物
     *
     * @param species 宠物种类：cat/dog/plant（MVP 三种）
     * @param name 给宠物起的名字
     * @param personality 性格类型
     */
    fun adoptPet(species: String, name: String, personality: String) {
        viewModelScope.launch {
            try {
                _error.value = null
                petRepository.adoptPet(species, name, personality)
            } catch (e: Exception) {
                _error.value = "领养失败: ${e.message}"
            }
        }
    }

    /**
     * 喂养宠物（完成一次关怀行为）
     *
     * @param type 关怀类型：water/walk/eye_rest/smile/exercise/breathe/sleep/chat
     */
    fun feedPet(type: String) {
        viewModelScope.launch {
            try {
                _error.value = null
                val oldPet = pet.value
                val newPet = petRepository.feedPet(type)

                // 检查升级
                val levelUpResult = petRepository.checkLevelUp()

                val expGained = if (oldPet != null) newPet.experience - oldPet.experience else 0
                val affinityGained = if (oldPet != null) newPet.affinity - oldPet.affinity else 0

                _feedResult.value = FeedResult(
                    expGained = expGained.coerceAtLeast(0),
                    affinityGained = affinityGained.coerceAtLeast(0),
                    didLevelUp = levelUpResult != null,
                    newLevel = levelUpResult?.level
                )
            } catch (e: Exception) {
                _error.value = "喂养失败: ${e.message}"
            }
        }
    }

    /**
     * 清除喂养结果提示
     */
    fun dismissFeedResult() {
        _feedResult.value = null
    }

    /**
     * 清除错误提示
     */
    fun dismissError() {
        _error.value = null
    }

    /**
     * 获取宠物成长阶段名称
     */
    fun getGrowthStage(level: Int): String = when {
        level in 1..5 -> "幼崽期"
        level in 6..15 -> "成长期"
        level in 16..25 -> "成熟期"
        level in 26..30 -> "伙伴期"
        else -> "未知"
    }

    /**
     * 获取宠物种类中文名
     */
    fun getSpeciesName(species: String): String = when (species) {
        "cat" -> "小橘猫"
        "dog" -> "小柴犬"
        "rabbit" -> "小兔子"
        "hamster" -> "小仓鼠"
        "cactus" -> "小仙人掌"
        "plant" -> "小绿萝"
        else -> species
    }

    /**
     * 获取宠物种类对应的 Drawable 资源 ID
     *
     * 根据 species 字符串返回对应的图片资源名称（不含 R.drawable 前缀），
     * 在 Compose 中通过 painterResource 使用。
     */
    fun getSpeciesDrawable(species: String): String = when (species) {
        "cat" -> "pet_cat_juzi"
        "dog" -> "pet_dog_doudou"
        "rabbit" -> "pet_rabbit_tuantuan"
        "hamster" -> "pet_hamster_qiuqiu"
        "cactus" -> "pet_cactus_cici"
        "plant" -> "pet_plant_yeye"
        else -> "pet_cat_juzi"
    }
}
