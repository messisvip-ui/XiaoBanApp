package com.xiaoban.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.xiaoban.app.data.local.entity.ChatSummaryEntity
import kotlinx.coroutines.flow.Flow

/**
 * 对话摘要 DAO（中期记忆）
 * 管理 AI 对历史对话的压缩摘要，用于节省上下文窗口
 */
@Dao
interface ChatSummaryDao {

    /**
     * 获取指定对话分组的所有摘要（按创建时间升序）
     */
    @Query("SELECT * FROM chat_summary WHERE conversation_id = :conversationId ORDER BY created_at ASC")
    fun getSummariesByConversation(conversationId: String): Flow<List<ChatSummaryEntity>>

    /**
     * 获取指定对话分组的所有摘要（一次性查询，用于构建 AI 上下文）
     */
    @Query("SELECT * FROM chat_summary WHERE conversation_id = :conversationId ORDER BY created_at ASC")
    suspend fun getSummariesByConversationOnce(conversationId: String): List<ChatSummaryEntity>

    /**
     * 获取最近 N 条摘要（全局，按创建时间倒序）
     */
    @Query("SELECT * FROM chat_summary ORDER BY created_at DESC LIMIT :limit")
    suspend fun getRecentSummaries(limit: Int): List<ChatSummaryEntity>

    /**
     * 获取需要跟进的摘要（follow_up_needed = true）
     */
    @Query("SELECT * FROM chat_summary WHERE follow_up_needed = 1 ORDER BY created_at DESC")
    fun getFollowUpSummaries(): Flow<List<ChatSummaryEntity>>

    /**
     * 插入一条摘要
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSummary(summary: ChatSummaryEntity)

    /**
     * 删除指定摘要
     */
    @Query("DELETE FROM chat_summary WHERE summary_id = :summaryId")
    suspend fun deleteSummary(summaryId: String)

    /**
     * 删除早于指定时间戳的所有摘要（用于定期清理过期记忆）
     */
    @Query("DELETE FROM chat_summary WHERE created_at < :timestamp")
    suspend fun deleteSummariesOlderThan(timestamp: Long)

    /**
     * 获取指定对话分组的摘要数量
     */
    @Query("SELECT COUNT(*) FROM chat_summary WHERE conversation_id = :conversationId")
    suspend fun getSummaryCount(conversationId: String): Int
}
