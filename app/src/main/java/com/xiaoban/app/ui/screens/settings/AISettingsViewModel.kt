package com.xiaoban.app.ui.screens.settings

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoban.app.domain.model.AiModelOption
import com.xiaoban.app.remote.AiModelListClient
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * AI 设置页 ViewModel。
 */
@HiltViewModel
class AISettingsViewModel @Inject constructor(
    private val prefs: SharedPreferences,
    private val modelListClient: AiModelListClient
) : ViewModel() {

    data class AISettingsUiState(
        val apiKey: String = "",
        val baseUrl: String = DEFAULT_BASE_URL,
        val modelName: String = DEFAULT_MODEL_NAME,
        val modelOptions: List<AiModelOption> = emptyList(),
        val isFetchingModels: Boolean = false,
        val modelListError: String? = null,
        val saveCompletedCount: Int = 0,
        val message: String? = null,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(loadSettings())
    val uiState: StateFlow<AISettingsUiState> = _uiState.asStateFlow()
    private var modelFetchJob: Job? = null

    fun updateApiKey(value: String) {
        _uiState.value = _uiState.value.copy(
            apiKey = value,
            modelOptions = if (value.isBlank()) emptyList() else _uiState.value.modelOptions,
            modelListError = null,
            isFetchingModels = if (value.isBlank()) false else _uiState.value.isFetchingModels,
            message = null,
            error = null
        )
        scheduleModelListFetch()
    }

    fun updateBaseUrl(value: String) {
        _uiState.value = _uiState.value.copy(
            baseUrl = value,
            modelListError = null,
            message = null,
            error = null
        )
        scheduleModelListFetch()
    }

    fun updateModelName(value: String) {
        _uiState.value = _uiState.value.copy(modelName = value, message = null, error = null)
    }

    fun selectModel(option: AiModelOption) {
        _uiState.value = _uiState.value.copy(
            modelName = option.id,
            modelListError = null,
            message = null,
            error = null
        )
    }

    fun refreshModels() {
        modelFetchJob?.cancel()
        modelFetchJob = viewModelScope.launch {
            fetchModels(showSuccessMessage = true)
        }
    }

    fun save() {
        val state = _uiState.value
        val normalizedBaseUrl = normalizeBaseUrl(state.baseUrl)
        val normalizedModel = state.modelName.trim().ifBlank { DEFAULT_MODEL_NAME }
        val selectedModel = state.modelOptions.firstOrNull { it.id == normalizedModel }
            ?: AiModelOption.fromId(normalizedModel)

        if (!normalizedBaseUrl.startsWith("http://") && !normalizedBaseUrl.startsWith("https://")) {
            _uiState.value = state.copy(error = "接口地址需要以 http:// 或 https:// 开头")
            return
        }

        prefs.edit()
            .putString("api_key", state.apiKey.trim())
            .putString("base_url", normalizedBaseUrl)
            .putString("model_name", normalizedModel)
            .putBoolean("model_supports_image", selectedModel.supportsImage)
            .putBoolean("model_supports_audio", selectedModel.supportsAudio)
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
            modelListError = null,
            message = "已恢复默认接口和模型",
            error = null
        )
        scheduleModelListFetch()
    }

    fun clearNotice() {
        _uiState.value = _uiState.value.copy(message = null, error = null)
    }

    fun consumeSaveCompleted() {
        _uiState.value = _uiState.value.copy(saveCompletedCount = 0)
    }

    private fun scheduleModelListFetch() {
        modelFetchJob?.cancel()
        val state = _uiState.value
        val key = state.apiKey.trim()
        val baseUrl = state.baseUrl.trim()

        if (key.length < MIN_API_KEY_LENGTH || !isValidUrl(baseUrl)) {
            return
        }

        modelFetchJob = viewModelScope.launch {
            delay(MODEL_FETCH_DEBOUNCE_MS)
            fetchModels(showSuccessMessage = false)
        }
    }

    private suspend fun fetchModels(showSuccessMessage: Boolean) {
        val state = _uiState.value
        val key = state.apiKey.trim()
        val normalizedBaseUrl = normalizeBaseUrl(state.baseUrl)

        if (key.isBlank()) {
            _uiState.value = state.copy(modelListError = "先填写 API Key")
            return
        }

        if (!isValidUrl(normalizedBaseUrl)) {
            _uiState.value = state.copy(modelListError = "接口地址需要以 http:// 或 https:// 开头")
            return
        }

        _uiState.value = state.copy(isFetchingModels = true, modelListError = null)
        try {
            val models = modelListClient.fetchModels(normalizedBaseUrl, key)
            val currentModel = _uiState.value.modelName.trim()
            val nextModel = chooseModel(currentModel, models)
            _uiState.value = _uiState.value.copy(
                baseUrl = normalizedBaseUrl,
                modelName = nextModel,
                modelOptions = models,
                isFetchingModels = false,
                modelListError = if (models.isEmpty()) "接口返回了空模型列表，可以继续手动填写模型名" else null,
                message = if (showSuccessMessage && models.isNotEmpty()) {
                    "已获取 ${models.size} 个模型"
                } else {
                    _uiState.value.message
                },
                error = null
            )
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                isFetchingModels = false,
                modelListError = humanizeModelFetchError(e),
                message = null
            )
        }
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

    private fun isValidUrl(value: String): Boolean {
        return value.startsWith("http://") || value.startsWith("https://")
    }

    private fun chooseModel(currentModel: String, models: List<AiModelOption>): String {
        if (models.isEmpty()) {
            return currentModel.ifBlank { DEFAULT_MODEL_NAME }
        }
        val current = currentModel.ifBlank { DEFAULT_MODEL_NAME }
        if (models.any { it.id == current }) {
            return current
        }
        if (current != DEFAULT_MODEL_NAME) {
            return current
        }
        return models.first().id
    }

    private fun humanizeModelFetchError(error: Exception): String {
        val message = error.message.orEmpty()
        return when {
            "401" in message || "403" in message -> "API Key 验证失败，检查一下 Key 是否完整"
            "404" in message -> "没有找到模型列表接口，检查接口地址是否正确"
            "timeout" in message.lowercase() -> "模型列表请求超时，可以稍后重试"
            else -> "暂时没取到模型列表，可以手动填写模型名"
        }
    }

    companion object {
        const val DEFAULT_BASE_URL = "https://api.deepseek.com/"
        const val DEFAULT_MODEL_NAME = "deepseek-v4-flash"
        private const val MIN_API_KEY_LENGTH = 12
        private const val MODEL_FETCH_DEBOUNCE_MS = 900L
    }
}
