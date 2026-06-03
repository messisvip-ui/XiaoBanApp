package com.xiaoban.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 成就实体
 * 游戏化成就系统，激励教师持续进行心理疗愈和自我关怀行为
 */
@Entity(
    tableName = "achievement",
    foreignKeys = [
        ForeignKey(
            entity = UserProfileEntity::class,
            parentColumns = ["user_id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("user_id")]
)
data class AchievementEntity(
    /** 成就唯一标识 */
    @PrimaryKey
    @ColumnInfo(name = "achievement_id")
    val achievementId: String,

    /** 所属用户 ID */
    @ColumnInfo(name = "user_id")
    val userId: String,

    /** 成就标题（如"水润守护者"） */
    @ColumnInfo(name = "title")
    val title: String,

    /** 成就描述 */
    @ColumnInfo(name = "description")
    val description: String,

    /** 图标资源名称（对应 drawable 资源） */
    @ColumnInfo(name = "icon_res")
    val iconRes: String,

    /**
     * 条件类型，定义成就的解锁方式：
     * streak_water   - 连续浇水天数
     * streak_overall - 连续任意关怀天数
     * total_water    - 累计浇水次数
     * total_exercise - 累计运动次数
     * total_chat     - 累计对话次数
     * pet_level      - 宠物达到指定等级
     */
    @ColumnInfo(name = "condition_type")
    val conditionType: String,

    /** 解锁所需的目标值 */
    @ColumnInfo(name = "target_value")
    val targetValue: Int,

    /** 当前进度值 */
    @ColumnInfo(name = "current_value")
    val currentValue: Int,

    /** 是否已解锁 */
    @ColumnInfo(name = "is_unlocked")
    val isUnlocked: Boolean = false,

    /** 解锁时间戳（毫秒，未解锁为 null） */
    @ColumnInfo(name = "unlocked_at")
    val unlockedAt: Long? = null
)
