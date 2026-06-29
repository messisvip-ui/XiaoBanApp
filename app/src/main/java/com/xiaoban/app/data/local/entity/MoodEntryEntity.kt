package com.xiaoban.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 心情记录实体
 * 每日心情打卡记录，支持 6 种心情状态和触发因素记录
 * 用于生成心情趋势图表，帮助教师自我觉察情绪变化
 */
@Entity(
    tableName = "mood_entry",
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
        Index(value = ["user_id", "date"], unique = true)
    ]
)
data class MoodEntryEntity(
    /** 记录唯一标识 (UUID) */
    @PrimaryKey
    @ColumnInfo(name = "entry_id")
    val entryId: String,

    /** 所属用户 ID */
    @ColumnInfo(name = "user_id")
    val userId: String,

    /** 记录日期，格式 "yyyy-MM-dd"（同一天只允许一条记录） */
    @ColumnInfo(name = "date")
    val date: String,

    /** 心情分数 1-6，对应 6 种心情状态 */
    @ColumnInfo(name = "mood_score")
    val moodScore: Int,

    /** 心情标签：happy/calm/tired/anxious/sad/angry */
    @ColumnInfo(name = "mood_label")
    val moodLabel: String,

    /** 触发因素（多个因素以逗号分隔） */
    @ColumnInfo(name = "triggers")
    val triggers: String? = null,

    /** 备注（当日心情文字描述） */
    @ColumnInfo(name = "note")
    val note: String? = null,

    /** AI生成的诗词 */
    @ColumnInfo(name = "poem_text")
    val poemText: String? = null,

    /** AI生成的共情语 */
    @ColumnInfo(name = "empathy_text")
    val empathyText: String? = null,

    /** 记录创建时间戳（毫秒） */
    @ColumnInfo(name = "created_at")
    val createdAt: Long
)
