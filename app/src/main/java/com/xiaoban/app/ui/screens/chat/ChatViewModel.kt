package com.xiaoban.app.ui.screens.chat

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoban.app.data.prompt.PromptAssembler
import com.xiaoban.app.domain.model.ChatMessageInfo
import com.xiaoban.app.domain.model.ChatResult
import com.xiaoban.app.domain.repository.IChatRepository
import com.xiaoban.app.domain.repository.IPetRepository
import com.xiaoban.app.domain.repository.IUserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

/**
 * 树洞 AI 对话 ViewModel
 *
 * 管理与宠物 AI 的对话交互，包括：
 * - 消息列表的实时监听
 * - 流式发送消息并逐步拼接 AI 回复
 * - 会话管理（自动创建/切换会话）
 * - 加载宠物人格设定
 */
@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: IChatRepository,
    private val petRepository: IPetRepository,
    private val userRepository: IUserRepository,
    private val promptAssembler: PromptAssembler,
    private val prefs: SharedPreferences
) : ViewModel() {

    // ========================================================================
    // UI State
    // ========================================================================

    data class ChatUiState(
        val messages: List<ChatMessageInfo> = emptyList(),
        val isStreaming: Boolean = false,
        val streamingText: String = "",
        val petName: String = "小伙伴",
        val petSpecies: String = "cat",
        val hasApiKey: Boolean = false,
        val error: String? = null
    )

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    /**
     * 当前对话 ID（每个用户默认一个主对话）
     */
    private var currentConversationId: String = "default_conversation"
    private var messagesJob: Job? = null

    init {
        loadPetInfo()
        refreshAiSettingsStatus()
    }

    // ========================================================================
    // Initialization
    // ========================================================================

    private fun loadPetInfo() {
        viewModelScope.launch {
            val pet = petRepository.getPet().first()
            if (pet != null) {
                _uiState.value = _uiState.value.copy(
                    petName = pet.name,
                    petSpecies = pet.species
                )
            }
        }
    }

    private fun loadMessages() {
        messagesJob?.cancel()
        messagesJob = viewModelScope.launch {
            chatRepository.getMessages(currentConversationId).collect { messages ->
                _uiState.value = _uiState.value.copy(messages = messages)
            }
        }
    }

    // ========================================================================
    // Actions
    // ========================================================================

    /**
     * 发送消息并获取流式 AI 回复
     *
     * @param content 用户输入的消息内容
     */
    fun sendMessage(content: String) {
        if (content.isBlank()) return
        if (_uiState.value.isStreaming) return // 防止重复发送
        if (!hasApiKey()) {
            _uiState.value = _uiState.value.copy(
                hasApiKey = false,
                error = "请先在 AI 设置中填写 API Key"
            )
            return
        }

        viewModelScope.launch {
            // 开始流式输出
            _uiState.value = _uiState.value.copy(
                isStreaming = true,
                streamingText = "",
                error = null
            )

            val streamBuilder = StringBuilder()

            try {
                val systemPrompt = buildSystemPrompt()
                chatRepository.sendMessage(
                    conversationId = currentConversationId,
                    content = content,
                    systemPrompt = systemPrompt
                ).collect { result ->
                    if (result.chunk != null) {
                        streamBuilder.append(result.chunk)
                        _uiState.value = _uiState.value.copy(
                            streamingText = streamBuilder.toString()
                        )
                    }

                    if (result.isComplete) {
                        _uiState.value = _uiState.value.copy(
                            isStreaming = false,
                            streamingText = ""
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isStreaming = false,
                    streamingText = "",
                    error = "发送失败: ${e.message}"
                )
            }
        }
    }

    /**
     * 获取宠物的 System Prompt（用于调试/展示）
     */
    suspend fun getSystemPrompt(): String {
        val pet = petRepository.getPet().first() ?: return "尚未领养宠物"
        return promptAssembler.assemble(pet)
    }

    /**
     * 切换或打开指定对话。
     */
    fun openConversation(conversationId: String) {
        if (conversationId.isBlank()) return
        if (currentConversationId == conversationId && messagesJob != null) return

        currentConversationId = conversationId
        _uiState.value = _uiState.value.copy(
            messages = emptyList(),
            streamingText = "",
            isStreaming = false,
            error = null
        )
        loadMessages()
    }

    /**
     * 清除错误
     */
    fun dismissError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    /**
     * 刷新 AI 设置状态。
     */
    fun refreshAiSettingsStatus() {
        _uiState.value = _uiState.value.copy(hasApiKey = hasApiKey())
    }

    /**
     * 开始新对话
     */
    fun startNewConversation() {
        currentConversationId = "conv_${UUID.randomUUID()}"
        _uiState.value = ChatUiState(
            petName = _uiState.value.petName,
            petSpecies = _uiState.value.petSpecies,
            hasApiKey = hasApiKey()
        )
        loadMessages()
    }

    private fun hasApiKey(): Boolean {
        return prefs.getString("api_key", "").orEmpty().trim().isNotBlank()
    }

    private suspend fun buildSystemPrompt(): String {
        val pet = petRepository.getPet().first()
        return if (pet != null) {
            promptAssembler.assemble(pet)
        } else {
            """
                你是“小伴”，一位温暖、耐心的教师心理支持伙伴。
                请用理解、鼓励、不过度评判的方式陪用户聊天。
            """.trimIndent()
        }
    }
}
