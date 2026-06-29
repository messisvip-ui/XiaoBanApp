package com.xiaoban.app.ui.screens.mood

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoban.app.domain.repository.IMoodRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MoodTrendViewModel @Inject constructor(
    private val moodRepository: IMoodRepository
) : ViewModel() {
    data class UiState(
        val scores: List<Int> = emptyList(),
        val labels: List<String> = emptyList(),
        val averageScore: Float = 0f,
        val maxScore: Int = 0,
        val distribution: List<Pair<String, Int>> = emptyList(),
        val isLoading: Boolean = true,
        val error: String? = null
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val moodLabelMap = mapOf(
        1 to "开心", 2 to "平静", 3 to "疲惫",
        4 to "焦虑", 5 to "难过", 6 to "生气"
    )

    init { loadTrend() }

    fun loadTrend(days: Int = 7) {
        viewModelScope.launch {
            try {
                val scores = moodRepository.getRecentMoodScores(days)
                if (scores.isEmpty()) {
                    _state.value = UiState(isLoading = false)
                    return@launch
                }
                val avg = if (scores.isNotEmpty()) scores.average().toFloat() else 0f
                val max = scores.maxOrNull() ?: 0
                val labels = (1..scores.size).map { "第${it}天" }
                val dist = scores.groupBy { moodLabelMap[it] ?: "未知" }
                    .mapValues { it.value.size }
                    .toList()
                    .sortedByDescending { it.second }

                _state.value = UiState(
                    scores = scores,
                    labels = labels,
                    averageScore = avg,
                    maxScore = max,
                    distribution = dist,
                    isLoading = false
                )
            } catch (e: Exception) {
                _state.value = UiState(isLoading = false, error = e.message)
            }
        }
    }

    fun dismissError() { _state.value = _state.value.copy(error = null) }
}
