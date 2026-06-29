package com.xiaoban.app.ui.screens.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoban.app.domain.repository.IChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatSettingsViewModel @Inject constructor(
    private val chatRepository: IChatRepository
) : ViewModel() {
    data class UiState(
        val messageCount: Int = 0,
        val isDeleting: Boolean = false,
        val deleted: Boolean = false,
        val error: String? = null
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun loadInfo(conversationId: String) {
        viewModelScope.launch {
            try {
                val count = chatRepository.getRecentMessages(conversationId, 999).size
                _state.value = _state.value.copy(messageCount = count)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message)
            }
        }
    }

    fun deleteConversation(conversationId: String) {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(isDeleting = true)
                chatRepository.deleteConversation(conversationId)
                _state.value = _state.value.copy(isDeleting = false, deleted = true)
            } catch (e: Exception) {
                _state.value = _state.value.copy(isDeleting = false, error = e.message)
            }
        }
    }

    fun dismissError() { _state.value = _state.value.copy(error = null) }
}