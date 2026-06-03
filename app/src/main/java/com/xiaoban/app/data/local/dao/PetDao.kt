package com.xiaoban.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.xiaoban.app.data.local.entity.PetEntity
import kotlinx.coroutines.flow.Flow

/**
 * 宠物 DAO
 * 提供宠物的基本信息管理、状态更新、等级经验操作
 */
@Dao
interface PetDao {

    /**
     * 根据用户 ID 获取宠物（Flow 响应式监听）
     * 每个用户通常只有一只宠物
     */
    @Query("SELECT * FROM pet WHERE user_id = :userId LIMIT 1")
    fun getPetByUserId(userId: String): Flow<PetEntity?>

    /**
     * 根据宠物 ID 获取宠物（Flow 响应式监听）
     */
    @Query("SELECT * FROM pet WHERE pet_id = :petId")
    fun getPetById(petId: String): Flow<PetEntity?>

    /**
     * 根据宠物 ID 获取宠物（一次性查询）
     */
    @Query("SELECT * FROM pet WHERE pet_id = :petId LIMIT 1")
    suspend fun getPetByIdOnce(petId: String): PetEntity?

    /**
     * 插入新宠物（领养时调用）
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPet(pet: PetEntity)

    /**
     * 更新宠物完整信息
     */
    @Update
    suspend fun updatePet(pet: PetEntity)

    /**
     * 更新宠物实时状态（心情、饥渴度、精力值）
     * 用于定时器或交互后快速刷新状态
     */
    @Query("UPDATE pet SET mood = :mood, hunger = :hunger, energy = :energy, updated_at = :updatedAt WHERE pet_id = :petId")
    suspend fun updatePetStatus(petId: String, mood: String, hunger: Int, energy: Int, updatedAt: Long = System.currentTimeMillis())

    /**
     * 更新宠物等级和经验（升级时调用）
     */
    @Query("UPDATE pet SET level = :level, experience = :experience, max_experience = :maxExperience, affinity = :affinity, updated_at = :updatedAt WHERE pet_id = :petId")
    suspend fun updatePetLevel(petId: String, level: Int, experience: Int, maxExperience: Int, affinity: Int, updatedAt: Long = System.currentTimeMillis())

    /**
     * 增加经验值和亲密度（关怀行为后调用）
     */
    @Query("UPDATE pet SET experience = experience + :expDelta, affinity = affinity + :affinityDelta, last_interaction_at = :interactionAt, updated_at = :updatedAt WHERE pet_id = :petId")
    suspend fun addExpAndAffinity(petId: String, expDelta: Int, affinityDelta: Int, interactionAt: Long = System.currentTimeMillis(), updatedAt: Long = System.currentTimeMillis())

    /**
     * 更新最后喂食时间
     */
    @Query("UPDATE pet SET last_fed_at = :fedAt, hunger = :hunger, updated_at = :updatedAt WHERE pet_id = :petId")
    suspend fun updateLastFed(petId: String, fedAt: Long, hunger: Int, updatedAt: Long = System.currentTimeMillis())

    /**
     * 更新装备的装饰物
     */
    @Query("UPDATE pet SET equipped_accessory_id = :accessoryId WHERE pet_id = :petId")
    suspend fun updateEquippedAccessory(petId: String, accessoryId: String?)

    /**
     * 删除宠物（放弃领养，谨慎使用）
     */
    @Query("DELETE FROM pet WHERE pet_id = :petId")
    suspend fun deletePet(petId: String)
}
