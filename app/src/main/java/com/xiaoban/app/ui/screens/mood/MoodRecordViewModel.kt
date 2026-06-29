package com.xiaoban.app.ui.screens.mood

import android.content.SharedPreferences
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.xiaoban.app.domain.model.MoodRecord
import com.xiaoban.app.domain.repository.IMoodRepository
import com.xiaoban.app.remote.AiApiService
import com.xiaoban.app.remote.dto.ChatRequest
import com.xiaoban.app.remote.dto.Message
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named

private val moodScoreMap = mapOf(
    "happy" to 6, "calm" to 5, "tired" to 2,
    "anxious" to 2, "sad" to 1, "angry" to 1
)

private val moodChineseMap = mapOf(
    "happy" to "开心", "calm" to "平静", "tired" to "疲惫",
    "anxious" to "焦虑", "sad" to "悲伤", "angry" to "生气"
)

private const val TAG = "MoodRecordVM"
private const val POEM_MAX_TOKENS = 1024

@HiltViewModel
class MoodRecordViewModel @Inject constructor(
    private val moodRepository: IMoodRepository,
    private val aiApiService: AiApiService,
    private val gson: Gson,
    private val prefs: SharedPreferences,
    @Named("model_name") private val modelName: String
) : ViewModel() {
    data class UiState(
        val selectedMood: String = "happy",
        val note: String = "",
        val isSaving: Boolean = false,
        val saved: Boolean = false,
        val isGeneratingPoem: Boolean = false,
        val poemText: String? = null,
        val empathyText: String? = null,
        val showPoemDialog: Boolean = false,
        val error: String? = null
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun selectMood(mood: String) { _state.value = _state.value.copy(selectedMood = mood) }
    fun updateNote(note: String) { _state.value = _state.value.copy(note = note) }
    fun dismissPoemDialog() {
        _state.value = _state.value.copy(showPoemDialog = false, saved = true)
    }

    fun save() {
        viewModelScope.launch {
            try {
                _state.value = _state.value.copy(isSaving = true)
                val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                val existing = moodRepository.getMoodByDate(today)
                val record = MoodRecord(
                    entryId = existing?.entryId ?: UUID.randomUUID().toString(),
                    userId = "default_user",
                    date = today,
                    moodScore = moodScoreMap[_state.value.selectedMood] ?: 3,
                    moodLabel = _state.value.selectedMood,
                    note = _state.value.note.ifBlank { null },
                    poemText = existing?.poemText,
                    empathyText = existing?.empathyText,
                    createdAt = existing?.createdAt ?: System.currentTimeMillis()
                )
                moodRepository.recordMood(record)
                _state.value = _state.value.copy(isSaving = false, saved = true)

                // 如果配置了 API Key，生成知音诗词
                val apiKey = prefs.getString("api_key", null)
                if (!apiKey.isNullOrBlank()) {
                    generatePoem(record)
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isSaving = false, error = e.message)
            }
        }
    }

    private suspend fun generatePoem(record: MoodRecord) {
        try {
            _state.value = _state.value.copy(isGeneratingPoem = true)
            val moodCn = moodChineseMap[record.moodLabel] ?: record.moodLabel
            val noteText = record.note ?: "无备注"

            val systemPrompt = buildString {
                append("你是一位温柔体贴的知音，擅长用中国古典诗词回应他人的心情。")
                append("用户今天的心情是「$moodCn」，他写下了这样的文字：「$noteText」。")
                append("请做两件事：")
                append("1) 用一句中国传统诗词（需含作者和出处）来回应用户的心情，诗词要和他的情绪相符；")
                append("2) 用「小伴看得出来」开头写一句温暖的共情之语。")
                append("回复格式严格如下（以 | 分隔三段）：")
                append("诗词原文 | 作者《出处》| 小伴看得出来……")
                append("只输出这一行最终内容，不要解释，不要分析。")
            }

            val request = ChatRequest(
                model = modelName.ifBlank { "deepseek-v4-flash" },
                messages = listOf(
                    Message(role = "system", content = systemPrompt),
                    Message(role = "user", content = "请为我的心情赋诗一句。")
                ),
                temperature = 0.8,
                maxTokens = POEM_MAX_TOKENS,
                stream = false
            )

            val response = withContext(Dispatchers.IO) {
                aiApiService.chatCompletion(request)
            }

            val fullContent = response.choices.firstOrNull()?.message?.content ?: ""
            val parts = fullContent.split("|").map { it.trim() }

            val poem = parts.getOrNull(0)
            val empathy = parts.getOrNull(2)
                ?: parts.getOrNull(1)?.takeIf { it.startsWith("小伴看得出来") }

            // 如果 AI 没按格式返回，降级处理
            val poemText = if (!poem.isNullOrBlank() && !poem.startsWith("小伴看得出来")) poem else null
            val empathyText = empathy?.takeIf { it.startsWith("小伴看得出来") }
            val displayPoem = poemText ?: fullContent.takeIf { it.isNotBlank() }

            // 更新数据库中的记录
            val updatedRecord = record.copy(
                poemText = displayPoem ?: record.poemText,
                empathyText = empathyText ?: record.empathyText
            )
            moodRepository.recordMood(updatedRecord)

            _state.value = _state.value.copy(
                isGeneratingPoem = false,
                poemText = displayPoem ?: record.poemText,
                empathyText = empathyText ?: record.empathyText,
                showPoemDialog = true
            )
        } catch (e: Exception) {
            Log.e(TAG, "生成诗词失败", e)
            _state.value = _state.value.copy(
                isGeneratingPoem = false,
                showPoemDialog = true,
                poemText = null,
                empathyText = null
            )
        }
    }

    fun dismissError() { _state.value = _state.value.copy(error = null) }
    fun dismissPoem() { _state.value = _state.value.copy(showPoemDialog = false) }
}
