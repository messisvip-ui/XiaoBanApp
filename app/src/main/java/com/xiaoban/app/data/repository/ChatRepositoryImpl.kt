package com.xiaoban.app.data.repository

import android.content.SharedPreferences
import android.util.Log
import com.google.gson.Gson
import com.xiaoban.app.data.local.dao.ChatMessageDao
import com.xiaoban.app.data.local.entity.ChatMessageEntity
import com.xiaoban.app.domain.model.ChatMessageInfo
import com.xiaoban.app.domain.model.ChatResult
import com.xiaoban.app.domain.repository.IChatRepository
import com.xiaoban.app.remote.AiApiService
import com.xiaoban.app.remote.dto.ChatRequest
import com.xiaoban.app.remote.dto.Message
import com.xiaoban.app.remote.dto.Role
import com.xiaoban.app.remote.dto.ErrorResponse
import com.xiaoban.app.remote.dto.StreamChunk
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import okhttp3.ResponseBody
import retrofit2.Response
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.SocketTimeoutException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 对话仓库实现（Data 层）
 *
 * 协调 [ChatMessageDao]（本地数据库）和 [AiApiService]（远端 AI 接口）
 * 完成消息的发送、接收、离线管理和收藏等操作。
 *
 * 核心特性：
 * - 流式对话：使用 SSE（Server-Sent Events）逐步接收 AI 回复
 * - 离线草稿：网络不可用时保存草稿，恢复后同步
 * - 上下文管理：自动构建包含历史消息和人格设定的 AI 请求
 */
@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val chatMessageDao: ChatMessageDao,
    private val aiApiService: AiApiService,
    private val gson: Gson,
    private val prefs: SharedPreferences
) : IChatRepository {

    // ========================================================================
    // 常量定义
    // ========================================================================

    companion object {
        private const val TAG = "ChatRepository"

        /** AI 对话默认使用的模型名称 */
        private const val DEFAULT_MODEL_NAME = "deepseek-v4-flash"

        /**
         * 宠物人格设定的 System Prompt
         *
         * ⚠️ 占位符：当前为静态简化版本，仅用于调试。
         * Phase B 实现 PromptAssembler 后，应替换为动态组装的 System Prompt，
         * 包含宠物性格、自定义口头禅、称呼方式、教师信息、记忆注入等完整配置。
         * 组装逻辑详见 SystemPrompt/assembly_guide.txt
         */
        private const val SYSTEM_PROMPT = """
            你是"小伴"，一只温暖的陪伴宠物。你的主人是一位教师，你需要：
            1. 用温暖、理解、鼓励的语气与主人交流
            2. 倾听主人的烦恼和压力，给予情感支持
            3. 适时提供实用的减压建议
            4. 保持可爱但不幼稚的性格
            5. 记住主人的偏好和历史交流内容
        """

        /** 构建 AI 上下文时包含的历史消息数量上限 */
        private const val HISTORY_LIMIT = 20

        /** API 请求超时时间（毫秒） */
        private const val API_TIMEOUT_MS = 60_000L

        /** SSE 数据行前缀 */
        private const val SSE_DATA_PREFIX = "data: "

        /** SSE 流结束标记 */
        private const val SSE_DONE_MARKER = "[DONE]"

        /** 上下文窗口保护比例：当估算 tokens 超过此比例时触发裁剪 */
        private const val CONTEXT_WINDOW_THRESHOLD = 0.7

        /** 各模型的上下文窗口上限（tokens），用于 token 裁剪判断 */
        private val MODEL_TOKEN_LIMITS = mapOf(
            "deepseek-v4-flash" to 65_536,
            "deepseek-v4-pro"  to 65_536,
            "deepseek-chat"    to 65_536,
            "gpt-4o"           to 128_000,
            "gpt-4o-mini"      to 128_000,
            "gpt-4-turbo"      to 128_000,
            "gpt-3.5-turbo"    to 16_385
        )

        /**
         * 快速估算文本的 token 数量（粗略近似：中文 ~1.5 字符/token，英文 ~4 字符/token）
         * 用于上下文窗口保护，非精确计数。
         */
        fun estimateTokenCount(text: String): Int {
            if (text.isEmpty()) return 0
            var chineseChars = 0
            var otherChars = 0
            for (c in text) {
                if (c in '\u4e00'..'\u9fff' || c in '\u3000'..'\u303f' || c in '\uff00'..'\uffef') {
                    chineseChars++
                } else if (!c.isWhitespace()) {
                    otherChars++
                }
            }
            // 中文字符约 1.5 个/token，其他约 4 字符/token
            return ((chineseChars / 1.5) + (otherChars / 4.0)).toInt().coerceAtLeast(1)
        }
    }

    // ========================================================================
    // 当前用户 ID（实际项目中应从 UserManager / Session 获取）
    // ========================================================================

    private fun currentUserId(): String = "default_user"

    private fun currentModelName(): String {
        return prefs.getString("model_name", DEFAULT_MODEL_NAME)
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: DEFAULT_MODEL_NAME
    }

    // ========================================================================
    // IChatRepository 接口实现
    // ========================================================================

    /**
     * 发送消息并获取流式 AI 回复
     *
     * 使用 Kotlin Flow 构建器实现流式传输：
     * 1. 保存用户消息到数据库
     * 2. 加载历史上下文
     * 3. 构建 AI 请求
     * 4. 调用流式 API 接口
     * 5. 逐行解析 SSE 数据，每个 chunk 通过 Flow emit 出去
     * 6. 流完成后保存完整的 AI 回复消息
     * 7. 发射最终完成结果
     *
     * @param conversationId 对话分组 ID
     * @param content 用户输入内容
     * @param systemPrompt 当前宠物动态组装后的 System Prompt
     * @return 流式结果的 Flow
     */
    override fun sendMessage(
        conversationId: String,
        content: String,
        systemPrompt: String?
    ): Flow<ChatResult> = flow {
        val now = System.currentTimeMillis()

        // ---- Step 1: 保存用户消息到本地数据库 ----
        val userMessageEntity = ChatMessageEntity(
            messageId = UUID.randomUUID().toString(),
            conversationId = conversationId,
            role = Role.USER,
            content = content,
            timestamp = now,
            tokenCount = null,
            isOfflineDraft = false,
            offlineWriteTime = null,
            isFavorite = false,
            summaryId = null
        )
        chatMessageDao.insertMessage(userMessageEntity)

        // ---- Step 2: 加载历史消息（用于构建 AI 上下文） ----
        val historyEntities = chatMessageDao.getRecentMessages(conversationId, HISTORY_LIMIT)
        // getRecentMessages 返回时间倒序，需要反转为正序
        var allHistoryMessages = historyEntities
            .reversed()
            .map { Message(role = it.role, content = it.content) }
            .toMutableList()

        // ---- Step 2.5: Token 预算检查与自动裁剪 ----
        val effectiveSystemPrompt = systemPrompt ?: SYSTEM_PROMPT
        val modelLimit = MODEL_TOKEN_LIMITS[currentModelName()] ?: 65_536
        val budget = (modelLimit * CONTEXT_WINDOW_THRESHOLD).toInt()

        // 固定开销：system prompt + 当前用户消息
        val fixedTokens = estimateTokenCount(effectiveSystemPrompt) + estimateTokenCount(content)
        // 为 AI 回复预留 20% 预算
        val availableForHistory = budget - fixedTokens - (budget * 0.2).toInt()

        var historyTokens = allHistoryMessages.sumOf { estimateTokenCount(it.content) }
        // 如果历史消息超出预算，从最旧的消息开始裁剪
        while (historyTokens > availableForHistory.coerceAtLeast(200) && allHistoryMessages.size > 2) {
            val removed = allHistoryMessages.removeAt(0)
            historyTokens -= estimateTokenCount(removed.content)
        }

        if (historyTokens > availableForHistory.coerceAtLeast(200)) {
            // 极端情况：只保留最近2条消息
            while (allHistoryMessages.size > 2) {
                val removed = allHistoryMessages.removeAt(0)
                historyTokens -= estimateTokenCount(removed.content)
            }
        }

        // ---- Step 3: 构建 AI 请求（流式） ----
        val request = ChatRequest.buildChat(
            model = currentModelName(),
            systemPrompt = systemPrompt ?: SYSTEM_PROMPT,
            userMessage = content,
            history = if (allHistoryMessages.isNotEmpty()) allHistoryMessages.dropLast(1) else emptyList(), // 排除刚插入的用户消息（已在 userMessage 中）
            stream = true
        )

        // ---- Step 4: 调用流式 API 接口 ----
        try {
            val response: Response<ResponseBody> = aiApiService.chatCompletionStream(request)

            if (!response.isSuccessful) {
                // API返回非成功状态码 - 尝试解析错误详情
                val errorBody = response.errorBody()?.string()
                val errorMsg = try {
                    errorBody?.let { gson.fromJson(it, ErrorResponse::class.java)?.error?.userFriendlyMessage() }
                } catch (_: Exception) { null }
                val fallback = errorMsg ?: "唔…我好像连接不上服务器了…等网络恢复再试试我呀 (${response.code()})"
                insertAssistantMessage(conversationId, fallback, null, isError = true)
                emit(ChatResult(
                    chunk = null,
                    isComplete = true,
                    fullContent = fallback
                ))
                return@flow
            }

            val body = response.body()
            if (body == null) {
                val fallback = "哎？我刚才好像走神了…你再说一遍好不好？"
                insertAssistantMessage(conversationId, fallback, null, isError = true)
                emit(ChatResult(
                    chunk = null,
                    isComplete = true,
                    fullContent = fallback
                ))
                return@flow
            }

            // ---- Step 5: 逐行解析 SSE 数据流 ----
            val fullContentBuilder = StringBuilder()
            val reader = BufferedReader(InputStreamReader(body.byteStream()))

            try {
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val currentLine = line ?: continue

                    // 跳过空行和非 data 行
                    if (!currentLine.startsWith(SSE_DATA_PREFIX)) continue

                    val data = currentLine.removePrefix(SSE_DATA_PREFIX).trim()

                    // 检查流结束标记
                    if (data == SSE_DONE_MARKER) break

                    try {
                        // 解析 JSON chunk
                        val chunk = gson.fromJson(data, StreamChunk::class.java)
                        val deltaContent = chunk.deltaContent()

                        if (!deltaContent.isNullOrEmpty()) {
                            fullContentBuilder.append(deltaContent)
                            // 发射增量文本块
                            emit(ChatResult(
                                chunk = deltaContent,
                                isComplete = false,
                                fullContent = null
                            ))
                        }

                        // 检查是否完成
                        if (chunk.isFinished()) break
                    } catch (e: Exception) {
                        Log.w(TAG, "解析 SSE chunk 失败: $data", e)
                        // 跳过无法解析的 chunk，继续处理后续数据
                    }
                }
            } finally {
                reader.close()
            }

            val fullContent = fullContentBuilder.toString()

            // ---- Step 6: 保存完整的 AI 回复到数据库 ----
            if (fullContent.isNotEmpty()) {
                insertAssistantMessage(conversationId, fullContent, null)
            }

            // ---- Step 7: 发射完成结果 ----
            emit(ChatResult(
                chunk = null,
                isComplete = true,
                fullContent = fullContent.ifEmpty { "唔…我刚才好像没听清，你再说一遍嘛~" }
            ))

        } catch (e: SocketTimeoutException) {
            Log.e(TAG, "API 请求超时", e)
            val fallback = "我想了好久还是没想出来…要不咱们换个话题试试？"
            insertAssistantMessage(conversationId, fallback, null, isError = true)
            emit(ChatResult(
                chunk = null,
                isComplete = true,
                fullContent = fallback
            ))
        } catch (e: Exception) {
            Log.e(TAG, "对话请求失败", e)
            val fallback = "哎呀，我好像卡住了…等网络好一点再找我聊天吧~"
            insertAssistantMessage(conversationId, fallback, null, isError = true)
            emit(ChatResult(
                chunk = null,
                isComplete = true,
                fullContent = fallback
            ))
        }
    }

    /**
     * 获取指定对话的所有消息（响应式监听）
     *
     * 将 Entity 列表转换为 Domain Model 列表，按时间升序排列。
     */
    override fun getMessages(conversationId: String): Flow<List<ChatMessageInfo>> {
        return chatMessageDao.getMessagesByConversation(conversationId)
            .map { entities -> entities.map { it.toDomain() } }
    }

    /**
     * 获取指定对话的最近 N 条消息（一次性查询）
     */
    override suspend fun getRecentMessages(conversationId: String, limit: Int): List<ChatMessageInfo> {
        return chatMessageDao.getRecentMessages(conversationId, limit)
            .map { it.toDomain() }
    }

    /**
     * 保存离线草稿
     *
     * 将用户编写的消息标记为离线草稿保存到数据库，
     * 待网络恢复后通过 [syncOfflineMessages] 统一发送。
     */
    override suspend fun saveOfflineDraft(conversationId: String, content: String) {
        val now = System.currentTimeMillis()
        val draftEntity = ChatMessageEntity(
            messageId = UUID.randomUUID().toString(),
            conversationId = conversationId,
            role = Role.USER,
            content = content,
            timestamp = now,
            tokenCount = null,
            isOfflineDraft = true,
            offlineWriteTime = now,
            isFavorite = false,
            summaryId = null
        )
        chatMessageDao.insertMessage(draftEntity)
    }

    /**
     * 同步离线消息
     *
     * 遍历所有离线草稿，逐条发送给 AI API。
     * 发送成功后将草稿标记置为 false，使其变为正式消息。
     * 如果某条发送失败，保留草稿状态，下次继续尝试。
     */
    override suspend fun syncOfflineMessages(conversationId: String) {
        val drafts = chatMessageDao.getOfflineDrafts(conversationId)

        for (draft in drafts) {
            try {
                // 构建非流式请求（离线同步使用非流式以提高效率）
                val request = ChatRequest.buildChat(
                    model = currentModelName(),
                    systemPrompt = SYSTEM_PROMPT,
                    userMessage = draft.content,
                    stream = false
                )

                val response = aiApiService.chatCompletion(request)
                val aiContent = response.firstContent()

                // 标记草稿已发送
                chatMessageDao.updateOfflineDraft(draft.messageId, isOfflineDraft = false)

                // 保存 AI 回复
                if (!aiContent.isNullOrEmpty()) {
                    val aiMessage = ChatMessageEntity(
                        messageId = UUID.randomUUID().toString(),
                        conversationId = conversationId,
                        role = Role.ASSISTANT,
                        content = aiContent,
                        timestamp = System.currentTimeMillis(),
                        tokenCount = response.usage?.totalTokens,
                        isOfflineDraft = false,
                        offlineWriteTime = null,
                        isFavorite = false,
                        summaryId = null
                    )
                    chatMessageDao.insertMessage(aiMessage)
                }
            } catch (e: Exception) {
                Log.w(TAG, "同步离线消息失败，messageId: ${draft.messageId}", e)
                // 保留草稿状态，继续处理下一条
            }
        }
    }

    /**
     * 切换消息收藏状态
     *
     * 先查询当前收藏状态，然后取反更新。
     */
    override suspend fun toggleFavorite(messageId: String) {
        // 使用 first() 获取当前收藏消息列表的首个发射值
        val favorites = chatMessageDao.getFavoriteMessages().first()
        val isCurrentlyFavorite = favorites.any { it.messageId == messageId }
        chatMessageDao.toggleFavorite(messageId, !isCurrentlyFavorite)
    }

    /**
     * 删除整个对话
     *
     * 删除指定对话分组下的所有消息记录。
     */
    override suspend fun deleteConversation(conversationId: String) {
        chatMessageDao.deleteMessagesByConversation(conversationId)
    }

    override suspend fun deleteMessage(messageId: String) {
        chatMessageDao.deleteMessage(messageId)
    }

    /**
     * 保存一条助手消息。
     */
    private suspend fun insertAssistantMessage(
        conversationId: String,
        content: String,
        tokenCount: Int?,
        isError: Boolean = false
    ) {
        val aiMessageEntity = ChatMessageEntity(
            messageId = UUID.randomUUID().toString(),
            conversationId = conversationId,
            role = Role.ASSISTANT,
            content = content,
            timestamp = System.currentTimeMillis(),
            tokenCount = tokenCount,
            isOfflineDraft = false,
            offlineWriteTime = null,
            isFavorite = false,
            summaryId = null,
            isError = isError
        )
        chatMessageDao.insertMessage(aiMessageEntity)
    }

    // ========================================================================
    // Entity <-> Domain Model 转换扩展函数
    // ========================================================================

    /**
     * 将 [ChatMessageEntity]（数据库实体）转换为 [ChatMessageInfo]（Domain 模型）
     */
    private fun ChatMessageEntity.toDomain(): ChatMessageInfo = ChatMessageInfo(
        messageId = messageId,
        conversationId = conversationId,
        role = role,
        content = content,
        timestamp = timestamp,
        tokenCount = tokenCount,
        isOfflineDraft = isOfflineDraft,
        offlineWriteTime = offlineWriteTime,
        isFavorite = isFavorite,
        summaryId = summaryId,
        isError = isError
    )

    /**
     * 将 [ChatMessageInfo]（Domain 模型）转换为 [ChatMessageEntity]（数据库实体）
     */
    private fun ChatMessageInfo.toEntity(): ChatMessageEntity = ChatMessageEntity(
        messageId = messageId,
        conversationId = conversationId,
        role = role,
        content = content,
        timestamp = timestamp,
        tokenCount = tokenCount,
        isOfflineDraft = isOfflineDraft,
        offlineWriteTime = offlineWriteTime,
        isFavorite = isFavorite,
        summaryId = summaryId,
        isError = isError
    )
}
