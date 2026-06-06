package com.xiaoban.app.data.repository

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonParser
import com.xiaoban.app.data.local.dao.ChatMessageDao
import com.xiaoban.app.data.local.dao.ChatSummaryDao
import com.xiaoban.app.data.local.dao.KeyMemoryDao
import com.xiaoban.app.data.local.entity.ChatMessageEntity
import com.xiaoban.app.data.local.entity.ChatSummaryEntity
import com.xiaoban.app.data.local.entity.KeyMemoryEntity
import com.xiaoban.app.domain.model.ChatMessageInfo
import com.xiaoban.app.domain.model.ChatSummaryInfo
import com.xiaoban.app.domain.model.KeyMemoryInfo
import com.xiaoban.app.domain.repository.IMemoryRepository
import com.xiaoban.app.remote.AiApiService
import com.xiaoban.app.remote.dto.ChatRequest
import com.xiaoban.app.remote.dto.Message
import com.xiaoban.app.remote.dto.Role
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 记忆仓库实现（Data 层）
 *
 * 协调 [KeyMemoryDao]（长期记忆）、[ChatSummaryDao]（中期记忆）、
 * [ChatMessageDao]（原始消息）和 [AiApiService]（AI 接口）
 * 完成记忆的提取、生成、存储和检索操作。
 *
 * 记忆系统分层架构：
 * - 短期记忆：当前对话的原始消息（ChatMessage）
 * - 中期记忆：对话摘要（ChatSummary）—— AI 压缩的历史对话
 * - 长期记忆：关键记忆（KeyMemory）—— AI 提取的用户重要信息
 */
@Singleton
class MemoryRepositoryImpl @Inject constructor(
    private val keyMemoryDao: KeyMemoryDao,
    private val chatSummaryDao: ChatSummaryDao,
    private val chatMessageDao: ChatMessageDao,
    private val aiApiService: AiApiService,
    private val gson: Gson
) : IMemoryRepository {

    // ========================================================================
    // 常量定义
    // ========================================================================

    companion object {
        private const val TAG = "MemoryRepository"

        /** AI 记忆提取和摘要使用的模型名称 */
        private const val MODEL_NAME = "deepseek-v4-flash"

        /** 记忆提取时对话文本作为单条消息发送 */
        private const val MEMORY_EXTRACT_MAX_TOKENS = 500

        /** 摘要生成的最大 token 数 */
        private const val SUMMARY_MAX_TOKENS = 300

        /** 记忆提取请求的 System Prompt */
        private val MEMORY_EXTRACTION_PROMPT = """
            你是一个记忆提取助手。请从以下对话中提取用户（教师）的关键信息，以 JSON 数组格式输出。
            每条记忆包含以下字段：
            - "category": 记忆分类（person/event/preference/stressor/experience）
            - "title": 记忆标题（简洁描述，如"小明-班上问题学生"）
            - "content": 记忆详细内容（完整描述该信息）
            - "importance": 重要程度（0.0-1.0，1.0为最重要）
            
            只输出 JSON 数组，不要有其他内容。如果没有值得记录的新信息，输出空数组 []。
            
            示例输出：
            [
              {"category": "stressor", "title": "班级纪律问题", "content": "用户最近因为班上几个学生的纪律问题感到很焦虑，尤其是上课时频繁交头接耳", "importance": 0.8},
              {"category": "preference", "title": "喜欢写日记", "content": "用户习惯通过写日记来释放情绪和整理思绪", "importance": 0.6},
              {"category": "person", "title": "李老师-同事好友", "content": "李老师是用户的同事兼好友，经常互相倾诉教学中的烦恼", "importance": 0.7}
            ]
        """.trimIndent()

        /** 摘要生成请求的 System Prompt */
        private val SUMMARY_GENERATION_PROMPT = """
            你是一个对话摘要助手。请根据以下对话内容，生成一个结构化的 JSON 摘要。
            输出格式如下（只输出 JSON，不要有其他内容）：
            {
              "summary": "摘要文本（不超过100字，概括对话的核心内容和情感走向）",
              "mood_tag": "情绪标签（从以下选择一个或多个：happy/calm/tired/anxious/sad/angry/hopeful/frustrated）",
              "follow_up_needed": false
            }
            
            follow_up_needed 为 true 的条件：
            - 用户提到了需要后续关注的问题（如"明天还有家长会"）
            - 用户表达了持续的负面情绪
            - 对话中提到了尚未解决的困难
        """.trimIndent()
    }

    // ========================================================================
    // 当前用户 ID
    // ========================================================================

    private fun currentUserId(): String = "default_user"

    // ========================================================================
    // IMemoryRepository 接口实现
    // ========================================================================

    /**
     * 获取指定用户的所有关键记忆（响应式监听）
     *
     * 将 Entity 列表通过 [toDomain] 转换为 Domain Model 列表。
     */
    override fun getKeyMemories(userId: String): Flow<List<KeyMemoryInfo>> {
        return keyMemoryDao.getMemoriesByUserId(userId)
            .map { entities -> entities.map { it.toDomain() } }
    }

    /**
     * 从对话文本中提取并保存关键记忆
     *
     * 完整流程：
     * 1. 构建记忆提取的 AI 请求（使用特定 System Prompt）
     * 2. 调用 AI API（非流式）获取 JSON 格式的记忆数据
     * 3. 解析 JSON 数组响应
     * 4. 为每条记忆生成 UUID 和时间戳，创建 KeyMemoryEntity
     * 5. 逐条保存到 key_memory 表
     *
     * 异常处理：
     * - JSON 解析失败时记录日志并跳过（不中断应用）
     * - API 调用失败时静默处理（记忆提取为非关键路径）
     *
     * @param conversationText 需要分析的对话文本内容
     * @param userId 用户 ID
     */
    override suspend fun extractAndSaveMemory(conversationText: String, userId: String) {
        try {
            // 构建记忆提取请求
            val messages = listOf(
                Message(role = Role.SYSTEM, content = MEMORY_EXTRACTION_PROMPT),
                Message(role = Role.USER, content = conversationText)
            )
            val request = ChatRequest(
                model = MODEL_NAME,
                messages = messages,
                temperature = 0.2,       // 低温度确保输出稳定
                maxTokens = MEMORY_EXTRACT_MAX_TOKENS,
                stream = false
            )

            // 调用 AI API
            val response = aiApiService.chatCompletion(request)
            val jsonContent = response.firstContent()

            if (jsonContent.isNullOrEmpty()) {
                Log.d(TAG, "AI 未返回记忆提取结果")
                return
            }

            // 解析 JSON 数组
            val jsonArray: JsonArray = try {
                // 尝试直接解析
                JsonParser.parseString(jsonContent.trim()).asJsonArray
            } catch (e: Exception) {
                // 如果直接解析失败，尝试提取 JSON 数组部分（AI 有时会包含额外文本）
                val startIdx = jsonContent.indexOf('[')
                val endIdx = jsonContent.lastIndexOf(']')
                if (startIdx >= 0 && endIdx > startIdx) {
                    JsonParser.parseString(jsonContent.substring(startIdx, endIdx + 1)).asJsonArray
                } else {
                    Log.w(TAG, "无法解析记忆提取结果: $jsonContent", e)
                    return
                }
            }

            val now = System.currentTimeMillis()

            // 逐条保存记忆
            for (element in jsonArray) {
                try {
                    val obj = element.asJsonObject
                    val category = obj.get("category")?.asString ?: "experience"
                    val title = obj.get("title")?.asString ?: ""
                    val content = obj.get("content")?.asString ?: continue
                    val importance = obj.get("importance")?.asFloat ?: 0.5f

                    // 跳过标题和内容都为空的记忆
                    if (title.isBlank() && content.isBlank()) continue

                    val memoryEntity = KeyMemoryEntity(
                        memoryId = UUID.randomUUID().toString(),
                        userId = userId,
                        category = category,
                        title = title,
                        content = content,
                        importance = importance.coerceIn(0f, 1f),
                        createdAt = now,
                        lastAccessedAt = now,
                        sourceMessageId = null
                    )
                    keyMemoryDao.insertMemory(memoryEntity)
                    Log.d(TAG, "保存关键记忆: [$category] $title")
                } catch (e: Exception) {
                    Log.w(TAG, "解析单条记忆失败", e)
                    // 跳过该条，继续处理下一条
                }
            }

            Log.d(TAG, "记忆提取完成，共处理 ${jsonArray.size()} 条记忆")

        } catch (e: Exception) {
            Log.e(TAG, "记忆提取流程异常", e)
            // 记忆提取为非关键路径，不抛出异常中断主流程
        }
    }

    /**
     * 为指定对话生成摘要并保存
     *
     * 完整流程：
     * 1. 将 ChatMessageInfo 列表转换为 AI 请求格式（Message）
     * 2. 构建摘要生成请求（使用特定 System Prompt）
     * 3. 调用 AI API（非流式）获取 JSON 格式的摘要
     * 4. 解析 summary / mood_tag / follow_up_needed 字段
     * 5. 创建 ChatSummaryEntity 并保存到 chat_summary 表
     * 6. 关联原始消息的 summary_id（标记这些消息已被摘要覆盖）
     *
     * @param conversationId 对话分组 ID
     * @param messages 需要摘要的消息列表
     */
    override suspend fun generateSummary(conversationId: String, messages: List<ChatMessageInfo>) {
        if (messages.isEmpty()) {
            Log.d(TAG, "消息列表为空，跳过摘要生成")
            return
        }

        try {
            // 将 Domain Model 转换为 API 请求格式
            val conversationMessages = messages.map { msg ->
                Message(role = msg.role, content = msg.content)
            }

            // 构建摘要请求
            val summaryMessages = buildList {
                add(Message(role = Role.SYSTEM, content = SUMMARY_GENERATION_PROMPT))
                addAll(conversationMessages)
            }
            val request = ChatRequest(
                model = MODEL_NAME,
                messages = summaryMessages,
                temperature = 0.3,
                maxTokens = SUMMARY_MAX_TOKENS,
                stream = false
            )

            // 调用 AI API
            val response = aiApiService.chatCompletion(request)
            val jsonContent = response.firstContent()

            if (jsonContent.isNullOrEmpty()) {
                Log.w(TAG, "AI 未返回摘要结果")
                return
            }

            // 解析 JSON 响应
            var summaryText: String
            var moodTag: String?
            var followUpNeeded: Boolean

            try {
                val jsonObj = JsonParser.parseString(jsonContent.trim()).asJsonObject
                summaryText = jsonObj.get("summary")?.asString
                    ?: jsonObj.get("summary_text")?.asString
                    ?: jsonContent.trim()  // fallback: 直接使用原始文本
                moodTag = jsonObj.get("mood_tag")?.asString
                followUpNeeded = jsonObj.get("follow_up_needed")?.asBoolean ?: false
            } catch (e: Exception) {
                // JSON 解析失败，使用原始文本作为摘要
                Log.w(TAG, "摘要 JSON 解析失败，使用原始文本", e)
                summaryText = jsonContent.trim().take(100)
                moodTag = null
                followUpNeeded = false
            }

            val now = System.currentTimeMillis()
            val summaryId = UUID.randomUUID().toString()

            // 保存摘要到数据库
            val summaryEntity = ChatSummaryEntity(
                summaryId = summaryId,
                conversationId = conversationId,
                summaryText = summaryText,
                moodTag = moodTag,
                followUpNeeded = followUpNeeded,
                messageCount = messages.size,
                createdAt = now
            )
            chatSummaryDao.insertSummary(summaryEntity)

            // 关联原始消息的 summary_id
            val messageIds = messages.map { it.messageId }
            if (messageIds.isNotEmpty()) {
                chatMessageDao.linkToSummary(summaryId, messageIds)
            }

            Log.d(TAG, "摘要生成完成: conversationId=$conversationId, 消息数=${messages.size}")

        } catch (e: Exception) {
            Log.e(TAG, "摘要生成流程异常", e)
            // 摘要生成为非关键路径，不抛出异常
        }
    }

    /**
     * 获取最近的对话摘要列表
     */
    override suspend fun getRecentSummaries(limit: Int): List<ChatSummaryInfo> {
        return chatSummaryDao.getRecentSummaries(limit)
            .map { it.toDomain() }
    }

    /**
     * 获取最相关的关键记忆
     *
     * 按重要度和最近访问时间排序，返回指定数量的记忆。
     * 同时更新被检索记忆的最后访问时间（用于追踪引用频率）。
     */
    override suspend fun getRelevantMemories(userId: String, limit: Int): List<KeyMemoryInfo> {
        val memories = keyMemoryDao.getRelevantMemories(userId, limit)

        // 更新被检索记忆的最后访问时间
        if (memories.isNotEmpty()) {
            val memoryIds = memories.map { it.memoryId }
            keyMemoryDao.updateLastAccessedBatch(memoryIds, System.currentTimeMillis())
        }

        return memories.map { it.toDomain() }
    }

    /**
     * 更新关键记忆
     *
     * 将 Domain Model 转换为 Entity 后更新到数据库。
     */
    override suspend fun updateMemory(memory: KeyMemoryInfo) {
        keyMemoryDao.updateMemory(memory.toEntity())
    }

    /**
     * 删除指定关键记忆
     */
    override suspend fun deleteMemory(memoryId: String) {
        keyMemoryDao.deleteMemory(memoryId)
    }

    /**
     * 清除指定用户的所有记忆
     *
     * 仅清除 key_memory 表中的数据，不影响 chat_summary 和 chat_message。
     */
    override suspend fun clearAllMemories(userId: String) {
        keyMemoryDao.deleteAllMemories(userId)
        Log.d(TAG, "已清除用户 $userId 的所有关键记忆")
    }

    // ========================================================================
    // Entity <-> Domain Model 转换扩展函数
    // ========================================================================

    /**
     * 将 [KeyMemoryEntity] 转换为 [KeyMemoryInfo]
     */
    private fun KeyMemoryEntity.toDomain(): KeyMemoryInfo = KeyMemoryInfo(
        memoryId = memoryId,
        userId = userId,
        category = category,
        title = title,
        content = content,
        importance = importance,
        createdAt = createdAt,
        lastAccessedAt = lastAccessedAt,
        sourceMessageId = sourceMessageId
    )

    /**
     * 将 [KeyMemoryInfo] 转换为 [KeyMemoryEntity]
     */
    private fun KeyMemoryInfo.toEntity(): KeyMemoryEntity = KeyMemoryEntity(
        memoryId = memoryId,
        userId = userId,
        category = category,
        title = title,
        content = content,
        importance = importance,
        createdAt = createdAt,
        lastAccessedAt = lastAccessedAt,
        sourceMessageId = sourceMessageId
    )

    /**
     * 将 [ChatSummaryEntity] 转换为 [ChatSummaryInfo]
     */
    private fun ChatSummaryEntity.toDomain(): ChatSummaryInfo = ChatSummaryInfo(
        summaryId = summaryId,
        conversationId = conversationId,
        summaryText = summaryText,
        moodTag = moodTag,
        followUpNeeded = followUpNeeded,
        messageCount = messageCount,
        createdAt = createdAt
    )

    /**
     * 将 [ChatMessageInfo] 转换为 [ChatMessageEntity]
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
        summaryId = summaryId
    )
}
