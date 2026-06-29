package com.xiaoban.app.ui.screens.chat

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.xiaoban.app.data.prompt.MbtiPetMatcher
import com.xiaoban.app.data.prompt.PromptAssembler
import com.xiaoban.app.domain.model.PetPersonalityVector
import com.xiaoban.app.domain.model.ChatMessageInfo
import com.xiaoban.app.domain.model.ChatResult
import com.xiaoban.app.domain.repository.IChatRepository
import com.xiaoban.app.domain.repository.IMemoryRepository
import com.xiaoban.app.domain.repository.IPetRepository
import com.xiaoban.app.domain.repository.IUserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.CancellationException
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
    private val memoryRepository: IMemoryRepository,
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
    private var petInfoJob: Job? = null
    private var sendJob: Job? = null

    init {
        loadPetInfo()
        refreshAiSettingsStatus()
    }

    // ========================================================================
    // Initialization
    // ========================================================================

    private fun loadPetInfo() {
        petInfoJob?.cancel()
        petInfoJob =
        viewModelScope.launch {
            petRepository.getPet().collect { pet ->
                _uiState.value = _uiState.value.copy(
                    petName = pet?.name ?: "小伙伴",
                    petSpecies = pet?.species ?: "cat"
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
    /**
     * 取消当前的流式输出
     */
    fun cancelStreaming() {
        sendJob?.cancel()
        sendJob = null
        _uiState.value = _uiState.value.copy(
            isStreaming = false,
            streamingText = ""
        )
    }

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

        sendJob = viewModelScope.launch {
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
                        // 对话完成后触发记忆提取
                        extractMemoryIfNeeded()
                        sendJob = null
                    }
                }
            } catch (_: CancellationException) {
                _uiState.value = _uiState.value.copy(
                    isStreaming = false,
                    streamingText = ""
                )
                sendJob = null
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isStreaming = false,
                    streamingText = "",
                    error = "发送失败: ${e.message}"
                )
                sendJob = null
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

    fun retryLastMessage() {
        val msgs = _uiState.value.messages
        if (msgs.isEmpty()) return
        val lastUser = msgs.findLast { it.role == "user" } ?: return
        val lastError = msgs.findLast { it.isError } ?: return

        viewModelScope.launch {
            chatRepository.deleteMessage(lastError.messageId)
        }
        sendMessage(lastUser.content)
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

    /**
     * 当对话消息积累到一定数量后，触发记忆提取和对话摘要生成
     */
    private suspend fun extractMemoryIfNeeded() {
        try {
            val messages = chatRepository.getRecentMessages(currentConversationId, 50)
            if (messages.size < 10) return // 消息不足10条时不触发

            val userId = "default_user"
            // 提取关键记忆
            val conversationText = messages.joinToString("\n") { msg ->
                "${msg.role}: ${msg.content}"
            }
            memoryRepository.extractAndSaveMemory(conversationText, userId)

            // 生成对话摘要
            if (messages.size >= 20) {
                memoryRepository.generateSummary(currentConversationId, messages)
            }
        } catch (e: Exception) {
            // 记忆提取失败不影响正常对话，静默处理
            android.util.Log.w("ChatViewModel", "Memory extraction failed: ${e.message}")
        }
    }

    private fun hasApiKey(): Boolean {
        return prefs.getString("api_key", "").orEmpty().trim().isNotBlank()
    }

    private suspend fun buildSystemPrompt(): String {
        val pet = petRepository.getPet().first()
        val profile = userRepository.getUserProfile().first()
        val mbtiType = profile?.mbtiType
        return if (pet != null) {
            // 获取人格向量
            val personalityVector = if (mbtiType != null) {
                MbtiPetMatcher.match(mbtiType).personalityVector
            } else null

            // 加载长期记忆（最重要的5条）
            val userId = "default_user"
            val memories = try {
                memoryRepository.getRelevantMemories(userId, limit = 5)
            } catch (e: Exception) {
                emptyList()
            }

            // 加载最近对话摘要（最近5段）
            val summaries = try {
                memoryRepository.getRecentSummaries(limit = 5)
            } catch (e: Exception) {
                emptyList()
            }

            val compatibilityProfile = mbtiType?.let { MbtiPetMatcher.match(it) }
            promptAssembler.assembleFull(
                pet = pet,
                mbtiType = mbtiType,
                personalityVector = personalityVector ?: PetPersonalityVector(),
                memories = memories,
                summaries = summaries,
                petProfile = compatibilityProfile,
                userProfile = profile
            )
        } else {
            """
                你是“小伴”，一位温暖、耐心的教师心理支持伙伴。
                请用理解、鼓励、不过度评判的方式陪用户聊天。
            """.trimIndent()
        }
    }
}
