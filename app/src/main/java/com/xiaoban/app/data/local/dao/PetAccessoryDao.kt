package com.xiaoban.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.xiaoban.app.data.local.entity.PetAccessoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * 宠物装饰物 DAO
 * 提供装饰物的查询、解锁和装备管理功能
 */
@Dao
interface PetAccessoryDao {

    /**
     * 获取指定宠物种类的所有装饰物（包含通用装饰物）
     * Flow 响应式监听
     */
    @Query("SELECT * FROM pet_accessory WHERE pet_species = :petSpecies OR pet_species = '*' ORDER BY required_level ASC, rarity ASC")
    fun getAccessoriesBySpecies(petSpecies: String): Flow<List<PetAccessoryEntity>>

    /**
     * 获取指定宠物种类已解锁的装饰物列表
     */
    @Query("SELECT * FROM pet_accessory WHERE (pet_species = :petSpecies OR pet_species = '*') AND is_unlocked = 1 ORDER BY type ASC, rarity ASC")
    suspend fun getUnlockedAccessories(petSpecies: String): List<PetAccessoryEntity>

    /**
     * 获取当前装备中的装饰物（每种类型最多一个）
     */
    @Query("SELECT * FROM pet_accessory WHERE (pet_species = :petSpecies OR pet_species = '*') AND is_equipped = 1")
    suspend fun getEquippedAccessories(petSpecies: String): List<PetAccessoryEntity>

    /**
     * 获取指定类型的装备中装饰物
     */
    @Query("SELECT * FROM pet_accessory WHERE (pet_species = :petSpecies OR pet_species = '*') AND type = :type AND is_equipped = 1 LIMIT 1")
    suspend fun getEquippedAccessoryByType(petSpecies: String, type: String): PetAccessoryEntity?

    /**
     * 解锁装饰物
     */
    @Query("UPDATE pet_accessory SET is_unlocked = 1 WHERE accessory_id = :accessoryId")
    suspend fun unlockAccessory(accessoryId: String)

    /**
     * 装备/卸下装饰物
     */
    @Query("UPDATE pet_accessory SET is_equipped = :isEquipped WHERE accessory_id = :accessoryId")
    suspend fun equipAccessory(accessoryId: String, isEquipped: Boolean)

    /**
     * 卸下指定类型的所有装饰物（换装前先卸下同类装备）
     */
    @Query("UPDATE pet_accessory SET is_equipped = 0 WHERE (pet_species = :petSpecies OR pet_species = '*') AND type = :type")
    suspend fun unequipAllByType(petSpecies: String, type: String)

    /**
     * 批量插入装饰物（初始化或版本更新时调用）
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccessories(accessories: List<PetAccessoryEntity>)

    /**
     * 插入单个装饰物
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccessory(accessory: PetAccessoryEntity)

    /**
     * 根据 ID 获取装饰物
     */
    @Query("SELECT * FROM pet_accessory WHERE accessory_id = :accessoryId LIMIT 1")
    suspend fun getAccessoryById(accessoryId: String): PetAccessoryEntity?

    /**
     * 获取所有装饰物（管理用途）
     */
    @Query("SELECT * FROM pet_accessory ORDER BY pet_species ASC, type ASC, required_level ASC")
    suspend fun getAllAccessories(): List<PetAccessoryEntity>

    /**
     * 响应式获取所有装饰物，用于跟随宠物等级/装备状态刷新商店 UI。
     */
    @Query("SELECT * FROM pet_accessory ORDER BY required_level ASC, required_affinity ASC")
    fun observeAllAccessories(): Flow<List<PetAccessoryEntity>>
}
