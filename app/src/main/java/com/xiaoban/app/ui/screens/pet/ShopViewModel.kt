package com.xiaoban.app.ui.screens.pet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoban.app.domain.model.PetAccessoryInfo
import com.xiaoban.app.domain.model.PetInfo
import com.xiaoban.app.domain.repository.IPetRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ShopViewModel @Inject constructor(
    private val petRepository: IPetRepository
) : ViewModel() {

    data class ShopUiState(
        val pet: PetInfo? = null,
        val accessories: List<PetAccessoryInfo> = emptyList(),
        val isLoading: Boolean = true
    )

    val state: StateFlow<ShopUiState> = combine(
        petRepository.getPet(),
        petRepository.getAccessoriesForCurrentPet()
    ) { pet, accessories ->
        ShopUiState(
            pet = pet,
            accessories = accessories,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ShopUiState()
    )

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun equip(accessory: PetAccessoryInfo) {
        viewModelScope.launch {
            try {
                petRepository.equipAccessory(accessory.accessoryId)
                _message.value = "已装备「${accessory.name}」"
            } catch (e: Exception) {
                _error.value = e.message ?: "装备失败"
            }
        }
    }

    fun unequip() {
        viewModelScope.launch {
            try {
                petRepository.equipAccessory(null)
                _message.value = "已卸下装扮"
            } catch (e: Exception) {
                _error.value = e.message ?: "卸下失败"
            }
        }
    }

    fun dismissMessage() {
        _message.value = null
    }

    fun dismissError() {
        _error.value = null
    }
}
