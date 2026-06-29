package com.xiaoban.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 对话消息实体
 * 存储用户与宠物 AI 之间的对话消息，支持离线草稿和收藏功能
 */
@Entity(
    tableName = "chat_message",
    indices = [
        Index("conversation_id"),
        Index("timestamp"),
        Index("summary_id")
    ]
)
data class ChatMessageEntity(
    /** 消息唯一标识 (UUID) */
    @PrimaryKey
    @ColumnInfo(name = "message_id")
    val messageId: String,

    /** 对话分组 ID（同一轮对话共享同一 ID） */
    @ColumnInfo(name = "conversation_id")
    val conversationId: String,

    /** 消息角色：user/assistant/system */
    @ColumnInfo(name = "role")
    val role: String,

    /** 消息文本内容 */
    @ColumnInfo(name = "content")
    val content: String,

    /** 消息时间戳（毫秒） */
    @ColumnInfo(name = "timestamp")
    val timestamp: Long,

    /** Token 数量（用于上下文窗口管理） */
    @ColumnInfo(name = "token_count")
    val tokenCount: Int? = null,

    /** 是否为离线草稿（离线时编写、尚未发送的消息） */
    @ColumnInfo(name = "is_offline_draft")
    val isOfflineDraft: Boolean = false,

    /** 离线时写入的时间戳 */
    @ColumnInfo(name = "offline_write_time")
    val offlineWriteTime: Long? = null,

    /** 是否已收藏 */
    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean = false,

    /** 关联的对话摘要 ID（消息被压缩后指向对应摘要） */
    @ColumnInfo(name = "summary_id")
    val summaryId: String? = null,

    /** 是否为错误回退消息（AI 请求失败时自动生成的提示） */
    @ColumnInfo(name = "is_error", defaultValue = "0")
    val isError: Boolean = false
)
