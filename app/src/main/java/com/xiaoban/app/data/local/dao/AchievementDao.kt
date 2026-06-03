package com.xiaoban.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.xiaoban.app.data.local.entity.AchievementEntity
import kotlinx.coroutines.flow.Flow

/**
 * 成就 DAO
 * 提供成就系统的查询、进度更新和解锁功能
 */
@Dao
interface AchievementDao {

    /**
     * 获取指定用户的所有成就（Flow 响应式监听）
     */
    @Query("SELECT * FROM achievement WHERE user_id = :userId ORDER BY is_unlocked DESC, achievement_id ASC")
    fun getAchievementsByUserId(userId: String): Flow<List<AchievementEntity>>

    /**
     * 获取已解锁的成就列表
     */
    @Query("SELECT * FROM achievement WHERE user_id = :userId AND is_unlocked = 1 ORDER BY unlocked_at DESC")
    suspend fun getUnlockedAchievements(userId: String): List<AchievementEntity>

    /**
     * 获取未解锁的成就列表
     */
    @Query("SELECT * FROM achievement WHERE user_id = :userId AND is_unlocked = 0 ORDER BY achievement_id ASC")
    suspend fun getLockedAchievements(userId: String): List<AchievementEntity>

    /**
     * 根据 ID 获取单个成就
     */
    @Query("SELECT * FROM achievement WHERE achievement_id = :achievementId LIMIT 1")
    suspend fun getAchievementById(achievementId: String): AchievementEntity?

    /**
     * 更新成就进度
     */
    @Query("UPDATE achievement SET current_value = :currentValue WHERE achievement_id = :achievementId")
    suspend fun updateProgress(achievementId: String, currentValue: Int)

    /**
     * 解锁成就
     */
    @Query("UPDATE achievement SET is_unlocked = 1, unlocked_at = :unlockedAt, current_value = target_value WHERE achievement_id = :achievementId")
    suspend fun unlockAchievement(achievementId: String, unlockedAt: Long)

    /**
     * 批量插入成就（通常在用户注册或版本更新时初始化）
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievements(achievements: List<AchievementEntity>)

    /**
     * 插入单个成就
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAchievement(achievement: AchievementEntity)

    /**
     * 获取指定用户已解锁成就数量
     */
    @Query("SELECT COUNT(*) FROM achievement WHERE user_id = :userId AND is_unlocked = 1")
    suspend fun getUnlockedCount(userId: String): Int

    /**
     * 获取指定条件类型的成就列表（如所有 streak_water 类型的成就）
     */
    @Query("SELECT * FROM achievement WHERE user_id = :userId AND condition_type = :conditionType ORDER BY target_value ASC")
    suspend fun getAchievementsByConditionType(userId: String, conditionType: String): List<AchievementEntity>

    /**
     * 批量更新某类型成就的进度
     */
    @Query("UPDATE achievement SET current_value = :currentValue WHERE user_id = :userId AND condition_type = :conditionType AND current_value < :currentValue AND is_unlocked = 0")
    suspend fun updateProgressByConditionType(userId: String, conditionType: String, currentValue: Int)
}
