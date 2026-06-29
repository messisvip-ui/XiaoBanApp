package com.xiaoban.app.domain.repository

import com.xiaoban.app.domain.model.ChatMessageInfo
import com.xiaoban.app.domain.model.ChatResult
import kotlinx.coroutines.flow.Flow

/**
 * 对话仓库接口（Domain 层）
 *
 * 定义对话相关的数据操作契约，包括流式发送消息、查询消息历史、
 * 离线草稿管理、收藏和删除对话等功能。
 *
 * 实现类 [ChatRepositoryImpl] 负责协调 ChatMessageDao（本地数据库）
 * 和 AiApiService（远端 AI 接口）完成具体操作。
 */
interface IChatRepository {

    /**
     * 发送消息并获取流式 AI 回复
     *
     * 完整流程：
     * 1. 将用户消息保存到本地数据库
     * 2. 构建包含历史上下文和人格设定的 AI 请求
     * 3. 调用 AI API 流式接口
     * 4. 以 Flow 方式逐步 yield 每个文本块
     * 5. 流完成后将完整的 AI 回复保存到数据库
     * 6. 发射 isComplete = true 的最终结果
     *
     * @param conversationId 对话分组 ID
     * @param content 用户输入的消息内容
     * @param systemPrompt 当前对话使用的 System Prompt；为空时由实现层使用默认 Prompt
     * @return 流式结果的 Flow，每个元素包含增量文本块或完成标记
     */
    fun sendMessage(
        conversationId: String,
        content: String,
        systemPrompt: String? = null
    ): Flow<ChatResult>

    /**
     * 获取指定对话的所有消息（响应式监听）
     *
     * 按时间升序返回消息列表，适用于 UI 聊天界面展示。
     * 使用 Flow 实时监听，新消息入库时自动刷新。
     *
     * @param conversationId 对话分组 ID
     * @return 消息列表的 Flow
     */
    fun getMessages(conversationId: String): Flow<List<ChatMessageInfo>>

    /**
     * 获取指定对话的最近 N 条消息（一次性查询）
     *
     * 按时间倒序返回，用于构建 AI 上下文窗口。
     *
     * @param conversationId 对话分组 ID
     * @param limit 返回的消息条数上限
     * @return 最近消息列表
     */
    suspend fun getRecentMessages(conversationId: String, limit: Int): List<ChatMessageInfo>

    /**
     * 保存离线草稿
     *
     * 当设备处于离线状态时，将用户编写的消息保存为草稿，
     * 标记 isOfflineDraft = true，待网络恢复后同步发送。
     *
     * @param conversationId 对话分组 ID
     * @param content 用户编写的消息内容
     */
    suspend fun saveOfflineDraft(conversationId: String, content: String)

    /**
     * 同步离线消息
     *
     * 将指定对话中所有离线草稿逐条发送到 AI API，
     * 发送成功后将 isOfflineDraft 标记置为 false。
     *
     * @param conversationId 对话分组 ID
     */
    suspend fun syncOfflineMessages(conversationId: String)

    /**
     * 切换消息收藏状态
     *
     * 如果当前已收藏则取消收藏，未收藏则添加收藏。
     *
     * @param messageId 消息 ID
     */
    suspend fun toggleFavorite(messageId: String)

    /**
     * 删除整个对话
     *
     * 删除指定对话分组下的所有消息记录。
     * 此操作不可撤销。
     *
     * @param conversationId 对话分组 ID
     */
    suspend fun deleteConversation(conversationId: String)

    /**
     * 删除单条消息
     */
    suspend fun deleteMessage(messageId: String)
}
