package com.xiaoban.app.ui.screens.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoban.app.data.local.dao.ChatMessageDao
import com.xiaoban.app.data.local.dao.ConversationSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatListViewModel @Inject constructor(
    private val chatMessageDao: ChatMessageDao
) : ViewModel() {
    data class UiState(
        val conversations: List<ConversationSummary> = emptyList(),
        val isLoading: Boolean = true
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val summaries = chatMessageDao.getConversationSummaries()
                _state.value = UiState(summaries, false)
            } catch (e: Exception) {
                _state.value = UiState(isLoading = false)
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            try {
                val summaries = chatMessageDao.getConversationSummaries()
                _state.value = UiState(summaries, false)
            } catch (e: Exception) {
                _state.value = UiState(isLoading = false)
            }
        }
    }

    fun deleteConversation(conversationId: String) {
        viewModelScope.launch {
            chatMessageDao.deleteMessagesByConversation(conversationId)
            val summaries = chatMessageDao.getConversationSummaries()
            _state.value = UiState(summaries, false)
        }
    }
}