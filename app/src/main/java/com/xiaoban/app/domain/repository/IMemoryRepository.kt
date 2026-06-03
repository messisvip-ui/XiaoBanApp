package com.xiaoban.app.domain.repository

import com.xiaoban.app.domain.model.ChatMessageInfo
import com.xiaoban.app.domain.model.ChatSummaryInfo
import com.xiaoban.app.domain.model.KeyMemoryInfo
import kotlinx.coroutines.flow.Flow

/**
 * 记忆仓库接口（Domain 层）
 *
 * 定义记忆系统的数据操作契约，包括：
 * - 长期记忆（关键记忆）：AI 从对话中提取的用户重要信息
 * - 中期记忆（对话摘要）：AI 对历史对话的压缩摘要
 *
 * 实现类 [MemoryRepositoryImpl] 负责协调 KeyMemoryDao、ChatSummaryDao
 * 和 AiApiService 完成记忆提取、存储和检索操作。
 */
interface IMemoryRepository {

    /**
     * 获取指定用户的所有关键记忆（响应式监听）
     *
     * 按创建时间倒序返回，适用于记忆管理界面展示。
     *
     * @param userId 用户 ID
     * @return 关键记忆列表的 Flow
     */
    fun getKeyMemories(userId: String): Flow<List<KeyMemoryInfo>>

    /**
     * 从对话文本中提取并保存关键记忆
     *
     * 完整流程：
     * 1. 构建记忆提取的 AI 请求（特定 System Prompt）
     * 2. 调用 AI API 获取 JSON 格式的记忆数据
     * 3. 解析 JSON 响应，提取 category/content/importance 字段
     * 4. 为每条记忆生成 UUID 和时间戳
     * 5. 保存到 key_memory 表
     *
     * @param conversationText 需要分析的对话文本内容
     * @param userId 用户 ID
     */
    suspend fun extractAndSaveMemory(conversationText: String, userId: String)

    /**
     * 为指定对话生成摘要并保存
     *
     * 完整流程：
     * 1. 将对话消息列表转换为 AI 请求格式
     * 2. 调用 AI API 生成摘要文本
     * 3. 提取情绪标签和跟进事项标记
     * 4. 保存到 chat_summary 表
     * 5. 关联原始消息的 summary_id
     *
     * @param conversationId 对话分组 ID
     * @param messages 需要摘要的消息列表
     */
    suspend fun generateSummary(conversationId: String, messages: List<ChatMessageInfo>)

    /**
     * 获取最近的对话摘要列表
     *
     * 全局范围按创建时间倒序返回，适用于对话列表界面展示。
     *
     * @param limit 返回的摘要条数上限
     * @return 最近摘要列表
     */
    suspend fun getRecentSummaries(limit: Int): List<ChatSummaryInfo>

    /**
     * 获取最相关的关键记忆
     *
     * 按重要度和最近访问时间排序，用于构建 AI 对话上下文。
     * 在每次对话开始时自动检索，让 AI 能够"记住"用户的历史信息。
     *
     * @param userId 用户 ID
     * @param limit 返回的记忆条数上限
     * @return 最相关的记忆列表
     */
    suspend fun getRelevantMemories(userId: String, limit: Int): List<KeyMemoryInfo>

    /**
     * 更新关键记忆
     *
     * 允许用户手动编辑 AI 提取的记忆内容（修正错误、补充信息等）。
     *
     * @param memory 更新后的记忆信息
     */
    suspend fun updateMemory(memory: KeyMemoryInfo)

    /**
     * 删除指定关键记忆
     *
     * @param memoryId 记忆 ID
     */
    suspend fun deleteMemory(memoryId: String)

    /**
     * 清除指定用户的所有记忆
     *
     * 通常在注销账号或重置数据时调用。
     *
     * @param userId 用户 ID
     */
    suspend fun clearAllMemories(userId: String)
}
