package com.xiaoban.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 离线预设话语实体
 * 当设备无网络时，宠物根据场景和心情自动展示的安慰/鼓励话语
 * 确保离线状态下仍有陪伴感
 */
@Entity(
    tableName = "offline_preset",
    indices = [
        Index("pet_species"),
        Index("category"),
        Index("priority")
    ]
)
data class OfflinePresetEntity(
    /** 预设唯一标识 (UUID) */
    @PrimaryKey
    @ColumnInfo(name = "preset_id")
    val presetId: String,

    /** 适用的宠物种类（"*" 表示所有种类通用） */
    @ColumnInfo(name = "pet_species")
    val petSpecies: String,

    /** 场景分类：greeting（问候）/comfort（安慰）/encourage（鼓励）/lonely（陪伴）/goodnight（晚安） */
    @ColumnInfo(name = "category")
    val category: String,

    /** 话语内容文本 */
    @ColumnInfo(name = "content")
    val content: String,

    /** 优先级 1-5（5 为最高，优先展示） */
    @ColumnInfo(name = "priority")
    val priority: Int,

    /** 心情触发条件表达式（如 "mood<=2" 表示心情分数 ≤2 时触发） */
    @ColumnInfo(name = "mood_condition")
    val moodCondition: String? = null,

    /** 是否启用 */
    @ColumnInfo(name = "is_active")
    val isActive: Boolean = true
)
