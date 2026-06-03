package com.xiaoban.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 对话摘要实体（中期记忆）
 * 当对话消息过多时，由 AI 对历史消息进行摘要压缩，节省上下文窗口
 */
@Entity(
    tableName = "chat_summary",
    indices = [
        Index("conversation_id"),
        Index("created_at")
    ]
)
data class ChatSummaryEntity(
    /** 摘要唯一标识 (UUID) */
    @PrimaryKey
    @ColumnInfo(name = "summary_id")
    val summaryId: String,

    /** 所属对话分组 ID */
    @ColumnInfo(name = "conversation_id")
    val conversationId: String,

    /** 摘要文本（50-100字，概括该段对话的核心内容） */
    @ColumnInfo(name = "summary_text")
    val summaryText: String,

    /** 情绪标签（从该段对话中提取的主要情绪） */
    @ColumnInfo(name = "mood_tag")
    val moodTag: String? = null,

    /** 是否有需要后续跟进的事项 */
    @ColumnInfo(name = "follow_up_needed")
    val followUpNeeded: Boolean = false,

    /** 本摘要包含的原始消息数量 */
    @ColumnInfo(name = "message_count")
    val messageCount: Int,

    /** 摘要创建时间戳（毫秒） */
    @ColumnInfo(name = "created_at")
    val createdAt: Long
)
