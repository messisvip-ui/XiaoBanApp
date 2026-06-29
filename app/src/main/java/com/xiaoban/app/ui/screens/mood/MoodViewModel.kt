package com.xiaoban.app.ui.screens.mood

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoban.app.domain.model.MoodRecord
import com.xiaoban.app.domain.repository.IMoodRepository
import com.xiaoban.app.ui.components.MoodOption
import android.content.SharedPreferences
import android.util.Log
import com.google.gson.Gson
import com.xiaoban.app.remote.AiApiService
import com.xiaoban.app.remote.dto.ChatRequest
import com.xiaoban.app.remote.dto.Message
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Named

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject

/**
 * 心情日历 ViewModel。
 */
@HiltViewModel
class MoodViewModel @Inject constructor(
    private val moodRepository: IMoodRepository,
    private val aiApiService: AiApiService,
    private val gson: Gson,
    private val prefs: SharedPreferences,
    @Named("model_name") private val modelName: String
) : ViewModel() {

    data class CalendarDayInfo(
        val date: String,
        val dayOfMonth: Int,
        val inCurrentMonth: Boolean,
        val isToday: Boolean,
        val moodScore: Int? = null,
        val moodLabel: String? = null
    )

    data class MoodUiState(
        val month: YearMonth = YearMonth.now(),
        val selectedDate: String = LocalDate.now().format(DATE_FORMATTER),
        val days: List<CalendarDayInfo> = emptyList(),
        val selectedMoodIndex: Int = -1,
        val note: String = "",
        val isSaving: Boolean = false,
        val saveCompletedCount: Int = 0,
        val isGeneratingPoem: Boolean = false,
        val poemText: String? = null,
        val empathyText: String? = null,
        val showPoemDialog: Boolean = false,
        val message: String? = null,
        val error: String? = null
    ) {
        val monthTitle: String
            get() = "${month.year}年${month.monthValue}月"
    }

    private val _uiState = MutableStateFlow(MoodUiState())
    val uiState: StateFlow<MoodUiState> = _uiState.asStateFlow()

    private var records: Map<String, MoodRecord> = emptyMap()
    private var observeJob: Job? = null

    init {
        observeMonth(YearMonth.now())
    }

    fun previousMonth() {
        val newMonth = _uiState.value.month.minusMonths(1)
        switchMonth(newMonth)
    }

    fun nextMonth() {
        val newMonth = _uiState.value.month.plusMonths(1)
        switchMonth(newMonth)
    }

    fun selectDate(date: String) {
        val record = records[date]
        _uiState.value = _uiState.value.copy(
            selectedDate = date,
            selectedMoodIndex = record?.let { moodIndexFromLabel(it.moodLabel) } ?: -1,
            note = record?.note.orEmpty(),
            poemText = record?.poemText,
            empathyText = record?.empathyText,
            message = null,
            error = null
        )
    }

    fun selectMood(index: Int, mood: MoodOption) {
        val safeIndex = if (mood.score > 0) index else -1
        _uiState.value = _uiState.value.copy(
            selectedMoodIndex = safeIndex,
            message = null,
            error = null
        )
    }

    fun updateNote(value: String) {
        _uiState.value = _uiState.value.copy(note = value, message = null, error = null)
    }

    fun saveMood() {
        val state = _uiState.value
        val selectedIndex = state.selectedMoodIndex

        if (selectedIndex < 0) {
            _uiState.value = state.copy(error = "先选一个今天的心情吧")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, error = null)
            try {
                val existing = records[state.selectedDate]
                val option = moodOptionByIndex(selectedIndex)
                val record = MoodRecord(
                    entryId = existing?.entryId ?: UUID.randomUUID().toString(),
                    userId = "default_user",
                    date = state.selectedDate,
                    moodScore = option.score,
                    moodLabel = moodLabelByIndex(selectedIndex),
                    note = state.note.trim().ifBlank { null },
                    poemText = existing?.poemText,
                    empathyText = existing?.empathyText,
                    createdAt = existing?.createdAt ?: System.currentTimeMillis()
                )

                moodRepository.recordMood(record)

                // 如果配置了 API Key，立即弹出对话框并生成知音诗词
                val apiKey = prefs.getString("api_key", null)
                if (!apiKey.isNullOrBlank()) {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        message = "心情已保存",
                        saveCompletedCount = _uiState.value.saveCompletedCount + 1,
                        showPoemDialog = true,
                        isGeneratingPoem = true,
                        poemText = record.poemText,
                        empathyText = record.empathyText
                    )
                    generatePoem(record)
                } else {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        message = "心情已保存",
                        saveCompletedCount = _uiState.value.saveCompletedCount + 1,
                        poemText = record.poemText,
                        empathyText = record.empathyText
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    error = "保存失败: ${e.message}"
                )
            }
        }
    }

    fun clearNotice() {
        _uiState.value = _uiState.value.copy(message = null, error = null)
    }

    fun consumeSaveCompleted() {
        _uiState.value = _uiState.value.copy(saveCompletedCount = 0)
    }

    private fun switchMonth(month: YearMonth) {
        val selected = if (month == YearMonth.now()) {
            LocalDate.now()
        } else {
            month.atDay(1)
        }.format(DATE_FORMATTER)

        _uiState.value = _uiState.value.copy(
            month = month,
            selectedDate = selected,
            selectedMoodIndex = -1,
            note = "",
            poemText = null,
            empathyText = null,
            message = null,
            error = null
        )
        observeMonth(month)
    }

    private fun observeMonth(month: YearMonth) {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            val start = month.atDay(1).format(DATE_FORMATTER)
            val end = month.atEndOfMonth().format(DATE_FORMATTER)

            moodRepository.getMoodEntries(start, end).collect { list ->
                records = list.associateBy { it.date }
                val selectedRecord = records[_uiState.value.selectedDate]
                _uiState.value = _uiState.value.copy(
                    days = buildCalendarDays(month, records),
                    selectedMoodIndex = selectedRecord?.let { moodIndexFromLabel(it.moodLabel) }
                        ?: _uiState.value.selectedMoodIndex,
                    note = selectedRecord?.note ?: _uiState.value.note,
                    poemText = selectedRecord?.poemText ?: _uiState.value.poemText,
                    empathyText = selectedRecord?.empathyText ?: _uiState.value.empathyText
                )
            }
        }
    }

    private fun buildCalendarDays(
        month: YearMonth,
        records: Map<String, MoodRecord>
    ): List<CalendarDayInfo> {
        val firstDay = month.atDay(1)
        val leadingDays = firstDay.dayOfWeek.value % 7
        val gridStart = firstDay.minusDays(leadingDays.toLong())
        val today = LocalDate.now()

        return (0 until 42).map { offset ->
            val date = gridStart.plusDays(offset.toLong())
            val dateText = date.format(DATE_FORMATTER)
            val record = records[dateText]
            CalendarDayInfo(
                date = dateText,
                dayOfMonth = date.dayOfMonth,
                inCurrentMonth = YearMonth.from(date) == month,
                isToday = date == today,
                moodScore = record?.moodScore,
                moodLabel = record?.moodLabel
            )
        }
    }

    private fun moodLabelByIndex(index: Int): String = when (index) {
        0 -> "happy"
        1 -> "happy"
        2 -> "calm"
        3 -> "tired"
        4 -> "sad"
        5 -> "angry"
        else -> "calm"
    }

    private fun moodIndexFromLabel(label: String): Int = when (label) {
        "happy" -> 0
        "calm" -> 2
        "tired" -> 3
        "sad" -> 4
        "angry" -> 5
        else -> -1
    }

    private fun moodOptionByIndex(index: Int): MoodOption {
        return DEFAULT_MOOD_OPTIONS.getOrElse(index) { DEFAULT_MOOD_OPTIONS[2] }
    }


    private suspend fun generatePoem(record: MoodRecord) {
        try {
            _uiState.value = _uiState.value.copy(isGeneratingPoem = true)
            val moodLabelMap = mapOf(
                "happy" to "开心", "calm" to "平静", "tired" to "疲惫",
                "anxious" to "焦虑", "sad" to "悲伤", "angry" to "生气"
            )
            val moodLabelCn = moodLabelMap[record.moodLabel] ?: record.moodLabel
            val noteText = record.note ?: "无备注"

            val systemPrompt = buildString {
                append("你是一位温柔体贴的知音，擅长用中国古典诗词回应他人的心情。")
                append("用户今天的心情是「$moodLabelCn」，他写下了这样的文字：「$noteText」。")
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

            val poemText = if (!poem.isNullOrBlank() && !poem.startsWith("小伴看得出来")) poem else null
            val empathyText = empathy?.takeIf { it.startsWith("小伴看得出来") }
            val displayPoem = poemText ?: fullContent.takeIf { it.isNotBlank() }

            moodRepository.recordMood(
                record.copy(
                    poemText = displayPoem ?: record.poemText,
                    empathyText = empathyText ?: record.empathyText
                )
            )

            _uiState.value = _uiState.value.copy(
                isGeneratingPoem = false,
                poemText = displayPoem ?: record.poemText,
                empathyText = empathyText ?: record.empathyText,
                showPoemDialog = true
            )
        } catch (e: Exception) {
            Log.e("MoodVM", "生成诗词失败", e)
            _uiState.value = _uiState.value.copy(
                isGeneratingPoem = false,
                showPoemDialog = true,
                poemText = null,
                empathyText = null
            )
        }
    }

    fun dismissPoem() {
        _uiState.value = _uiState.value.copy(showPoemDialog = false)
    }

    companion object {
        private val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        private const val POEM_MAX_TOKENS = 1024

        private val DEFAULT_MOOD_OPTIONS = listOf(
            MoodOption("😊", "开心", 5),
            MoodOption("🥰", "幸福", 6),
            MoodOption("😌", "平静", 4),
            MoodOption("😔", "低落", 2),
            MoodOption("😢", "难过", 1),
            MoodOption("😤", "烦躁", 1)
        )
    }
}
