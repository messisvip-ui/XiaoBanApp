package com.xiaoban.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.xiaoban.app.data.local.entity.ChatMessageEntity
import kotlinx.coroutines.flow.Flow

/**
 * 对话消息 DAO
 * 提供对话消息的存储、查询、离线草稿管理和收藏功能
 */
@Dao
interface ChatMessageDao {

    /**
     * 获取指定对话分组的所有消息（按时间升序，用于 UI 展示）
     */
    @Query("SELECT * FROM chat_message WHERE conversation_id = :conversationId ORDER BY timestamp ASC")
    fun getMessagesByConversation(conversationId: String): Flow<List<ChatMessageEntity>>

    /**
     * 获取指定对话分组的最近 N 条消息（按时间倒序，用于构建 AI 上下文）
     */
    @Query("SELECT * FROM chat_message WHERE conversation_id = :conversationId ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getRecentMessages(conversationId: String, limit: Int): List<ChatMessageEntity>

    /**
     * 获取指定对话分组的所有离线草稿
     */
    @Query("SELECT * FROM chat_message WHERE conversation_id = :conversationId AND is_offline_draft = 1 ORDER BY offline_write_time ASC")
    suspend fun getOfflineDrafts(conversationId: String): List<ChatMessageEntity>

    /**
     * 获取所有收藏的消息（按时间倒序）
     */
    @Query("SELECT * FROM chat_message WHERE is_favorite = 1 ORDER BY timestamp DESC")
    fun getFavoriteMessages(): Flow<List<ChatMessageEntity>>

    /**
     * 插入一条消息
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    /**
     * 批量插入消息
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<ChatMessageEntity>)

    /**
     * 更新消息的离线草稿状态（发送成功后置为 false）
     */
    @Query("UPDATE chat_message SET is_offline_draft = :isOfflineDraft WHERE message_id = :messageId")
    suspend fun updateOfflineDraft(messageId: String, isOfflineDraft: Boolean)

    /**
     * 切换消息收藏状态
     */
    @Query("UPDATE chat_message SET is_favorite = :isFavorite WHERE message_id = :messageId")
    suspend fun toggleFavorite(messageId: String, isFavorite: Boolean)

    /**
     * 关联消息到摘要（消息压缩后设置 summary_id）
     */
    @Query("UPDATE chat_message SET summary_id = :summaryId WHERE message_id IN (:messageIds)")
    suspend fun linkToSummary(summaryId: String, messageIds: List<String>)

    /**
     * 删除指定对话分组的所有消息
     */
    @Query("DELETE FROM chat_message WHERE conversation_id = :conversationId")
    suspend fun deleteMessagesByConversation(conversationId: String)

    /**
     * 获取指定对话分组的消息总数
     */
    @Query("SELECT COUNT(*) FROM chat_message WHERE conversation_id = :conversationId")
    suspend fun getMessageCount(conversationId: String): Int

    /**
     * 获取指定对话分组中尚未关联摘要的消息数量
     */
    @Query("SELECT COUNT(*) FROM chat_message WHERE conversation_id = :conversationId AND summary_id IS NULL")
    suspend fun getUnsummarizedMessageCount(conversationId: String): Int

    /**
     * 获取会话列表（每个conversationId取最新一条消息预览）
     */
    @Query("""
        SELECT conversation_id, 
               MAX(timestamp) as last_time, 
               (SELECT content FROM chat_message WHERE conversation_id = c.conversation_id AND role = 'user' ORDER BY timestamp ASC LIMIT 1) as first_user_msg,
               COUNT(*) as msg_count
        FROM chat_message c
        GROUP BY conversation_id
        ORDER BY last_time DESC
    """)
    suspend fun getConversationSummaries(): List<ConversationSummary>

    /**
     * 删除单条消息
     */
    @Query("DELETE FROM chat_message WHERE message_id = :messageId")
    suspend fun deleteMessage(messageId: String)
}

data class ConversationSummary(
    val conversation_id: String,
    val last_time: Long,
    val first_user_msg: String?,
    val msg_count: Int
)
