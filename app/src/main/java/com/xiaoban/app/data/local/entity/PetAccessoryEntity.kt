package com.xiaoban.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 宠物装饰物实体
 * 存储可在宠物界面装备的装饰物品，通过等级和亲密度解锁
 */
@Entity(
    tableName = "pet_accessory",
    indices = [
        Index("pet_species"),
        Index("type")
    ]
)
data class PetAccessoryEntity(
    /** 装饰物唯一标识 */
    @PrimaryKey
    @ColumnInfo(name = "accessory_id")
    val accessoryId: String,

    /** 适用的宠物种类（"*" 表示所有种类通用） */
    @ColumnInfo(name = "pet_species")
    val petSpecies: String,

    /** 装饰物名称 */
    @ColumnInfo(name = "name")
    val name: String,

    /** 装饰物类型：hat（帽子）/scarf（围巾）/glasses（眼镜）/background（背景）/special（特殊） */
    @ColumnInfo(name = "type")
    val type: String,

    /** 图标资源名称 */
    @ColumnInfo(name = "icon_res")
    val iconRes: String,

    /** 解锁所需宠物等级 */
    @ColumnInfo(name = "required_level")
    val requiredLevel: Int,

    /** 解锁所需亲密度 */
    @ColumnInfo(name = "required_affinity")
    val requiredAffinity: Int,

    /** 稀有度：common（普通）/rare（稀有）/epic（史诗）/legendary（传说） */
    @ColumnInfo(name = "rarity")
    val rarity: String,

    /** 是否已解锁（满足等级和亲密度条件后解锁） */
    @ColumnInfo(name = "is_unlocked")
    val isUnlocked: Boolean = false,

    /** 是否正在装备中（同类型只能装备一个） */
    @ColumnInfo(name = "is_equipped")
    val isEquipped: Boolean = false
)
