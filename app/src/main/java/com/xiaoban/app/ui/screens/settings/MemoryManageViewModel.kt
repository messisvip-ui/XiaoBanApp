package com.xiaoban.app.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoban.app.domain.model.KeyMemoryInfo
import com.xiaoban.app.domain.repository.IMemoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MemoryManageViewModel @Inject constructor(
    private val memoryRepository: IMemoryRepository
) : ViewModel() {
    data class UiState(
        val memories: List<KeyMemoryInfo> = emptyList(),
        val isLoading: Boolean = true,
        val error: String? = null
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val userId = "default_user"

    init { loadMemories() }

    fun loadMemories() {
        viewModelScope.launch {
            try {
                memoryRepository.getKeyMemories(userId).collect { memories ->
                    _state.value = UiState(memories, false)
                }
            } catch (e: Exception) {
                _state.value = UiState(isLoading = false, error = e.message)
            }
        }
    }

    fun deleteMemory(memoryId: String) {
        viewModelScope.launch {
            try { memoryRepository.deleteMemory(memoryId) }
            catch (e: Exception) { _state.value = _state.value.copy(error = e.message) }
        }
    }

    fun updateMemory(memory: KeyMemoryInfo) {
        viewModelScope.launch {
            try { memoryRepository.updateMemory(memory) }
            catch (e: Exception) { _state.value = _state.value.copy(error = e.message) }
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            try { memoryRepository.clearAllMemories(userId); loadMemories() }
            catch (e: Exception) { _state.value = _state.value.copy(error = e.message) }
        }
    }

    fun dismissError() { _state.value = _state.value.copy(error = null) }
}
