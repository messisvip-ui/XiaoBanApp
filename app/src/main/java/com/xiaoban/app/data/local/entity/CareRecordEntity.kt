package com.xiaoban.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 关怀记录实体
 * 记录用户对宠物执行的各类关怀行为（浇水、散步、护眼休息等）
 */
@Entity(
    tableName = "care_record",
    foreignKeys = [
        ForeignKey(
            entity = PetEntity::class,
            parentColumns = ["pet_id"],
            childColumns = ["pet_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserProfileEntity::class,
            parentColumns = ["user_id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("pet_id"),
        Index("user_id"),
        Index("completed_at")
    ]
)
data class CareRecordEntity(
    /** 记录唯一标识 (UUID) */
    @PrimaryKey
    @ColumnInfo(name = "record_id")
    val recordId: String,

    /** 关联的宠物 ID */
    @ColumnInfo(name = "pet_id")
    val petId: String,

    /** 关联的用户 ID */
    @ColumnInfo(name = "user_id")
    val userId: String,

    /** 关怀类型：water/walk/eye_rest/smile/exercise/breathe/sleep/chat */
    @ColumnInfo(name = "type")
    val type: String,

    /** 完成时间戳（毫秒） */
    @ColumnInfo(name = "completed_at")
    val completedAt: Long,

    /** 本次行为获得的经验值 */
    @ColumnInfo(name = "exp_gained")
    val expGained: Int,

    /** 本次行为获得的亲密度 */
    @ColumnInfo(name = "affinity_gained")
    val affinityGained: Int,

    /** 备注（可选） */
    @ColumnInfo(name = "note")
    val note: String? = null
)
