package com.xiaoban.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 关键记忆实体（长期记忆）
 * 存储 AI 从对话中提取的重要信息，如用户偏好、重要人物、压力来源等
 * 在后续对话中可被检索引用，实现跨会话的个性化陪伴
 */
@Entity(
    tableName = "key_memory",
    foreignKeys = [
        ForeignKey(
            entity = UserProfileEntity::class,
            parentColumns = ["user_id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("user_id"),
        Index("category"),
        Index("importance")
    ]
)
data class KeyMemoryEntity(
    /** 记忆唯一标识 (UUID) */
    @PrimaryKey
    @ColumnInfo(name = "memory_id")
    val memoryId: String,

    /** 所属用户 ID */
    @ColumnInfo(name = "user_id")
    val userId: String,

    /** 记忆类别：person（重要人物）/event（事件）/preference（偏好）/stressor（压力源） */
    @ColumnInfo(name = "category")
    val category: String,

    /** 记忆标题（如"小明-班上问题学生"） */
    @ColumnInfo(name = "title")
    val title: String,

    /** 记忆详细内容 */
    @ColumnInfo(name = "content")
    val content: String,

    /** 重要度评分 0.0-1.0，影响检索优先级 */
    @ColumnInfo(name = "importance")
    val importance: Float,

    /** 记忆创建时间戳（毫秒） */
    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    /** 最后被 AI 引用/访问的时间戳 */
    @ColumnInfo(name = "last_accessed_at")
    val lastAccessedAt: Long,

    /** 来源消息 ID（可追溯到哪条对话消息产生了这条记忆） */
    @ColumnInfo(name = "source_message_id")
    val sourceMessageId: String? = null
)
