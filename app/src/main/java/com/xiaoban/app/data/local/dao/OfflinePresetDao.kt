package com.xiaoban.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.xiaoban.app.data.local.entity.OfflinePresetEntity
import kotlinx.coroutines.flow.Flow

/**
 * 离线预设话语 DAO
 * 提供离线场景下宠物话语的查询和管理功能
 */
@Dao
interface OfflinePresetDao {

    /**
     * 获取指定宠物种类和场景分类的所有已启用预设
     * 按优先级降序排列（高优先的先展示）
     */
    @Query("SELECT * FROM offline_preset WHERE (pet_species = :petSpecies OR pet_species = '*') AND category = :category AND is_active = 1 ORDER BY priority DESC")
    suspend fun getPresetsByCategory(petSpecies: String, category: String): List<OfflinePresetEntity>

    /**
     * 获取指定宠物种类和场景分类的预设（Flow 响应式）
     */
    @Query("SELECT * FROM offline_preset WHERE (pet_species = :petSpecies OR pet_species = '*') AND category = :category AND is_active = 1 ORDER BY priority DESC")
    fun getPresetsByCategoryFlow(petSpecies: String, category: String): Flow<List<OfflinePresetEntity>>

    /**
     * 根据心情条件获取预设话语
     * 查询带有心情条件且匹配的预设，以及无心情条件的通用预设
     */
    @Query("SELECT * FROM offline_preset WHERE (pet_species = :petSpecies OR pet_species = '*') AND is_active = 1 AND (mood_condition IS NOT NULL AND CAST(SUBSTR(mood_condition, INSTR(mood_condition, '<=') + 2) AS INTEGER) >= :moodScore) ORDER BY priority DESC")
    suspend fun getPresetsByMoodCondition(petSpecies: String, moodScore: Int): List<OfflinePresetEntity>

    /**
     * 获取指定场景的随机一条预设话语
     * 使用 SQLite RANDOM() 实现随机选取
     */
    @Query("SELECT * FROM offline_preset WHERE (pet_species = :petSpecies OR pet_species = '*') AND category = :category AND is_active = 1 ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomPreset(petSpecies: String, category: String): OfflinePresetEntity?

    /**
     * 根据心情条件和场景获取随机预设
     */
    @Query("SELECT * FROM offline_preset WHERE (pet_species = :petSpecies OR pet_species = '*') AND category = :category AND is_active = 1 AND (mood_condition IS NULL OR mood_condition = :moodCondition) ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomPresetWithMood(petSpecies: String, category: String, moodCondition: String?): OfflinePresetEntity?

    /**
     * 批量插入预设话语（初始化或更新时调用）
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPresets(presets: List<OfflinePresetEntity>)

    /**
     * 插入单条预设
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: OfflinePresetEntity)

    /**
     * 启用/禁用预设
     */
    @Query("UPDATE offline_preset SET is_active = :isActive WHERE preset_id = :presetId")
    suspend fun setActive(presetId: String, isActive: Boolean)

    /**
     * 获取所有预设（管理用途）
     */
    @Query("SELECT * FROM offline_preset ORDER BY category ASC, priority DESC")
    suspend fun getAllPresets(): List<OfflinePresetEntity>

    /**
     * 按分类获取预设数量统计
     */
    @Query("SELECT category, COUNT(*) as count FROM offline_preset WHERE is_active = 1 GROUP BY category")
    suspend fun getPresetCountByCategory(): List<PresetCategoryCount>
}

/**
 * 预设分类统计结果
 */
data class PresetCategoryCount(
    val category: String,
    val count: Int
)
