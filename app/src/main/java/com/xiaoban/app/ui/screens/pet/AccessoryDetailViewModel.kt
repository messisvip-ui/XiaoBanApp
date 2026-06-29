package com.xiaoban.app.ui.screens.pet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoban.app.domain.model.PetAccessoryInfo
import com.xiaoban.app.domain.model.PetInfo
import com.xiaoban.app.domain.repository.IPetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccessoryDetailViewModel @Inject constructor(
    private val petRepository: IPetRepository
) : ViewModel() {

    data class AccessoryDetailUiState(
        val pet: PetInfo? = null,
        val accessory: PetAccessoryInfo? = null,
        val isLoading: Boolean = true,
        val error: String? = null,
        val message: String? = null
    )

    private val _state = MutableStateFlow(AccessoryDetailUiState())
    val state: StateFlow<AccessoryDetailUiState> = _state.asStateFlow()

    private var currentAccessoryId: String? = null

    fun load(accessoryId: String) {
        if (currentAccessoryId == accessoryId && !_state.value.isLoading) return
        currentAccessoryId = accessoryId
        refresh()
    }

    fun equip() {
        val accessory = _state.value.accessory ?: return
        viewModelScope.launch {
            try {
                petRepository.equipAccessory(accessory.accessoryId)
                _state.value = _state.value.copy(message = "已装备「${accessory.name}」")
                refresh(keepMessage = true)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message ?: "装备失败")
            }
        }
    }

    fun unequip() {
        viewModelScope.launch {
            try {
                petRepository.equipAccessory(null)
                _state.value = _state.value.copy(message = "已卸下装扮")
                refresh(keepMessage = true)
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = e.message ?: "卸下失败")
            }
        }
    }

    fun dismissMessage() {
        _state.value = _state.value.copy(message = null)
    }

    fun dismissError() {
        _state.value = _state.value.copy(error = null)
    }

    private fun refresh(keepMessage: Boolean = false) {
        val accessoryId = currentAccessoryId ?: return
        viewModelScope.launch {
            val previousMessage = _state.value.message
            _state.value = _state.value.copy(isLoading = true, error = null)
            val pet = petRepository.getPet().first()
            val accessory = petRepository.getAccessoryById(accessoryId)
            _state.value = AccessoryDetailUiState(
                pet = pet,
                accessory = accessory,
                isLoading = false,
                error = if (accessory == null) "没有找到这件装扮" else null,
                message = if (keepMessage) previousMessage else null
            )
        }
    }
}
