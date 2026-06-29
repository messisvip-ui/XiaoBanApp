package com.xiaoban.app.ui.screens.mbti

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoban.app.domain.model.MbtiQuestion
import com.xiaoban.app.domain.model.MbtiQuestions
import com.xiaoban.app.domain.model.PetCompatibilityProfile
import com.xiaoban.app.data.prompt.MbtiPetMatcher
import com.xiaoban.app.domain.repository.IUserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MbtiUiState(
    val currentQuestionIndex: Int = 0,
    val questions: List<MbtiQuestion> = MbtiQuestions.list,
    val answers: Map<String, Int> = emptyMap(),
    val mbtiType: String? = null,
    val compatibilityProfile: PetCompatibilityProfile? = null,
    val isTesting: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class MbtiTestViewModel @Inject constructor(
    private val userRepository: IUserRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(MbtiUiState())
    val uiState = _uiState.asStateFlow()

    fun selectOption(optionA: Boolean) {
        val s = _uiState.value
        val q = s.questions[s.currentQuestionIndex]
        val dim = q.dimension
        val cur = s.answers[dim] ?: 0
        val newAnswers = s.answers.toMutableMap()
        newAnswers[dim] = cur + if (optionA) 1 else -1
        val nextIdx = s.currentQuestionIndex + 1
        if (nextIdx < s.questions.size) {
            _uiState.value = s.copy(currentQuestionIndex = nextIdx, answers = newAnswers)
        } else {
            calculateResult(newAnswers)
        }
    }

    private fun calculateResult(answers: Map<String, Int>) {
        val ei = if ((answers["E-I"] ?: 0) > 0) "E" else "I"
        val sn = if ((answers["S-N"] ?: 0) > 0) "S" else "N"
        val tf = if ((answers["T-F"] ?: 0) > 0) "T" else "F"
        val jp = if ((answers["J-P"] ?: 0) > 0) "J" else "P"
        val mbti = ei + sn + tf + jp
        val compatibilityProfile = MbtiPetMatcher.match(mbti)
        // Save to user profile
        viewModelScope.launch {
            userRepository.updateMbtiType(mbti)
        }
        _uiState.value = _uiState.value.copy(
            isTesting = false,
            mbtiType = mbti,
            compatibilityProfile = compatibilityProfile
        )
    }

    fun dismissError() { _uiState.value = _uiState.value.copy(error = null) }
}