package com.xiaoban.app.ui.screens.settings

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/**
 * AI 设置页 ViewModel。
 */
@HiltViewModel
class AISettingsViewModel @Inject constructor(
    private val prefs: SharedPreferences
) : ViewModel() {

    data class AISettingsUiState(
        val apiKey: String = "",
        val baseUrl: String = DEFAULT_BASE_URL,
        val modelName: String = DEFAULT_MODEL_NAME,
        val saveCompletedCount: Int = 0,
        val message: String? = null,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(loadSettings())
    val uiState: StateFlow<AISettingsUiState> = _uiState.asStateFlow()

    fun updateApiKey(value: String) {
        _uiState.value = _uiState.value.copy(apiKey = value, message = null, error = null)
    }

    fun updateBaseUrl(value: String) {
        _uiState.value = _uiState.value.copy(baseUrl = value, message = null, error = null)
    }

    fun updateModelName(value: String) {
        _uiState.value = _uiState.value.copy(modelName = value, message = null, error = null)
    }

    fun save() {
        val state = _uiState.value
        val normalizedBaseUrl = normalizeBaseUrl(state.baseUrl)
        val normalizedModel = state.modelName.trim().ifBlank { DEFAULT_MODEL_NAME }

        if (!normalizedBaseUrl.startsWith("http://") && !normalizedBaseUrl.startsWith("https://")) {
            _uiState.value = state.copy(error = "接口地址需要以 http:// 或 https:// 开头")
            return
        }

        prefs.edit()
            .putString("api_key", state.apiKey.trim())
            .putString("base_url", normalizedBaseUrl)
            .putString("model_name", normalizedModel)
            .apply()

        _uiState.value = state.copy(
            baseUrl = normalizedBaseUrl,
            modelName = normalizedModel,
            saveCompletedCount = state.saveCompletedCount + 1,
            message = "AI 设置已保存",
            error = null
        )
    }

    fun resetDefaults() {
        prefs.edit()
            .putString("base_url", DEFAULT_BASE_URL)
            .putString("model_name", DEFAULT_MODEL_NAME)
            .apply()

        _uiState.value = _uiState.value.copy(
            baseUrl = DEFAULT_BASE_URL,
            modelName = DEFAULT_MODEL_NAME,
            message = "已恢复默认接口和模型",
            error = null
        )
    }

    fun clearNotice() {
        _uiState.value = _uiState.value.copy(message = null, error = null)
    }

    fun consumeSaveCompleted() {
        _uiState.value = _uiState.value.copy(saveCompletedCount = 0)
    }

    private fun loadSettings(): AISettingsUiState {
        return AISettingsUiState(
            apiKey = prefs.getString("api_key", "").orEmpty(),
            baseUrl = prefs.getString("base_url", DEFAULT_BASE_URL).orEmpty().ifBlank { DEFAULT_BASE_URL },
            modelName = prefs.getString("model_name", DEFAULT_MODEL_NAME).orEmpty().ifBlank { DEFAULT_MODEL_NAME }
        )
    }

    private fun normalizeBaseUrl(value: String): String {
        val trimmed = value.trim().ifBlank { DEFAULT_BASE_URL }
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }

    companion object {
        const val DEFAULT_BASE_URL = "https://api.deepseek.com/"
        const val DEFAULT_MODEL_NAME = "deepseek-chat"
    }
}
