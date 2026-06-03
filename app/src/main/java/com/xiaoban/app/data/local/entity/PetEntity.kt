package com.xiaoban.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 宠物实体
 * 存储宠物的基本信息、状态、等级与亲密度系统
 */
@Entity(
    tableName = "pet",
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
data class PetEntity(
    /** 宠物唯一标识 (UUID) */
    @PrimaryKey
    @ColumnInfo(name = "pet_id")
    val petId: String,

    /** 所属用户 ID */
    @ColumnInfo(name = "user_id")
    val userId: String,

    /** 宠物名字 */
    @ColumnInfo(name = "name")
    val name: String,

    /** 宠物种类：cat/dog/rabbit/hamster/cactus/plant */
    @ColumnInfo(name = "species")
    val species: String,

    /** 性格类型：warm_cute/tsundere/rational/energetic/wise/custom */
    @ColumnInfo(name = "personality")
    val personality: String,

    /** 自定义性格描述（当 personality 为 custom 时使用） */
    @ColumnInfo(name = "custom_personality")
    val customPersonality: String? = null,

    /** 自定义口头禅 */
    @ColumnInfo(name = "custom_catchphrase")
    val customCatchphrase: String? = null,

    /** 称呼主人的方式：主人/老师/姓名/昵称 */
    @ColumnInfo(name = "address_as")
    val addressAs: String = "主人",

    /** 回复长度偏好：short/medium/long */
    @ColumnInfo(name = "reply_length")
    val replyLength: String = "medium",

    /** 是否在对话中使用颜文字 */
    @ColumnInfo(name = "use_kaomoji")
    val useKaomoji: Boolean = true,

    /** 宠物等级（1-30） */
    @ColumnInfo(name = "level")
    val level: Int = 1,

    /** 当前经验值 */
    @ColumnInfo(name = "experience")
    val experience: Int = 0,

    /** 当前等级升级所需经验值 */
    @ColumnInfo(name = "max_experience")
    val maxExperience: Int = 100,

    /** 亲密度（无上限） */
    @ColumnInfo(name = "affinity")
    val affinity: Int = 0,

    /** 当前心情：happy/normal/sleepy/sad */
    @ColumnInfo(name = "mood")
    val mood: String = "happy",

    /** 饥渴度 0-100 */
    @ColumnInfo(name = "hunger")
    val hunger: Int = 50,

    /** 精力值 0-100 */
    @ColumnInfo(name = "energy")
    val energy: Int = 80,

    /** 当前装备的装饰物 ID */
    @ColumnInfo(name = "equipped_accessory_id")
    val equippedAccessoryId: String? = null,

    /** 领养时间戳（毫秒） */
    @ColumnInfo(name = "birthday")
    val birthday: Long,

    /** 最后一次喂食时间戳 */
    @ColumnInfo(name = "last_fed_at")
    val lastFedAt: Long,

    /** 最后一次互动时间戳 */
    @ColumnInfo(name = "last_interaction_at")
    val lastInteractionAt: Long,

    /** 创建时间戳 */
    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    /** 最后更新时间戳 */
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)
