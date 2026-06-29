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
 * 成长墙 ViewModel
 *
 * 展示宠物成长历程和里程碑。基于宠物资质和状态计算成就。
 * 后续版本可集成树洞聊天统计和心情签到数据。
 */
@HiltViewModel
class GrowthWallViewModel @Inject constructor(
    private val petRepository: IPetRepository
) : ViewModel() {

    data class GrowthData(
        val pet: PetInfo?,
        val totalConversations: Int = 0,
        val totalMessages: Int = 0,
        val totalMoodChecks: Int = 0,
        val currentStreak: Int = 0
    )

    val pet: StateFlow<PetInfo?> = petRepository.getPet()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val growthData: StateFlow<GrowthData> = MutableStateFlow(GrowthData(null))

    fun milestones(): List<Milestone> {
        val pet = pet.value ?: return emptyList()
        val results = mutableListOf<Milestone>()

        // 相遇里程碑
        results.add(Milestone("相遇的那一天", "你领养了 ${pet.name}", "heart", true))

        // 等级里程碑
        when {
            pet.level >= 25 -> results.addAll(
                listOf(
                    Milestone("新手期突破", "${pet.name} 达到 Lv.5 成长期", "star", true),
                    Milestone("茁壮成长", "${pet.name} 达到 Lv.15 成熟期", "star", true),
                    Milestone("深厚羁绊", "${pet.name} 达到 Lv.25 伙伴期", "star", true)
                )
            )
            pet.level >= 15 -> results.addAll(
                listOf(
                    Milestone("新手期突破", "${pet.name} 达到 Lv.5 成长期", "star", true),
                    Milestone("茁壮成长", "${pet.name} 达到 Lv.15 成熟期", "star", true)
                )
            )
            pet.level >= 5 -> results.add(
                Milestone("新手期突破", "${pet.name} 达到 Lv.5 成长期", "star", true)
            )
        }

        // 亲密度里程碑
        if (pet.affinity >= 50)
            results.add(Milestone("心有灵犀", "亲密度达到 50 点", "heart", true))
        if (pet.affinity >= 80)
            results.add(Milestone("最佳伙伴", "亲密度达到 80 点", "heart", true))

        // 经验值里程碑
        if (pet.experience >= 100)
            results.add(Milestone("经验达人", "累计获得 100 点经验", "star", true))
        if (pet.experience >= 500)
            results.add(Milestone("成长的足迹", "累计获得 500 点经验", "star", true))

        // 精力管理里程碑（高精力表示规律照顾）
        results.add(
            if (pet.energy >= 80)
                Milestone("精力充沛", "保持精力 80% 以上", "streak", true)
            else
                Milestone("精力充沛", "保持精力 80% 以上", "streak", false)
        )

        // 心情管理里程碑
        results.add(
            if (pet.mood == "happy")
                Milestone("快乐伙伴", "让小伙伴保持开心状态", "mood", true)
            else
                Milestone("快乐伙伴", "让小伙伴保持开心状态", "mood", false)
        )

        return results
    }
}

data class Milestone(
    val title: String,
    val description: String,
    val icon: String,
    val achieved: Boolean
)
