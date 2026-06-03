package com.xiaoban.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.xiaoban.app.data.local.entity.MoodEntryEntity
import kotlinx.coroutines.flow.Flow

/**
 * 心情记录 DAO
 * 提供心情打卡的录入、查询、趋势分析等功能
 */
@Dao
interface MoodEntryDao {

    /**
     * 获取指定用户的所有心情记录（Flow 响应式监听，按日期倒序）
     */
    @Query("SELECT * FROM mood_entry WHERE user_id = :userId ORDER BY date DESC")
    fun getEntriesByUserId(userId: String): Flow<List<MoodEntryEntity>>

    /**
     * 获取指定日期的心情记录（每天最多一条）
     */
    @Query("SELECT * FROM mood_entry WHERE user_id = :userId AND date = :date LIMIT 1")
    suspend fun getEntryByDate(userId: String, date: String): MoodEntryEntity?

    /**
     * 获取日期范围内的心情记录（用于生成趋势图表）
     * @param startDate 起始日期 "yyyy-MM-dd"
     * @param endDate 结束日期 "yyyy-MM-dd"
     */
    @Query("SELECT * FROM mood_entry WHERE user_id = :userId AND date >= :startDate AND date <= :endDate ORDER BY date ASC")
    suspend fun getEntriesByDateRange(userId: String, startDate: String, endDate: String): List<MoodEntryEntity>

    /**
     * 获取最近 N 天的心情分数列表（用于计算平均心情、趋势分析）
     * 返回按日期升序排列的心情分数
     */
    @Query("SELECT mood_score FROM mood_entry WHERE user_id = :userId ORDER BY date DESC LIMIT :days")
    suspend fun getRecentMoodScores(userId: String, days: Int): List<Int>

    /**
     * 获取最近 N 天的完整心情记录
     */
    @Query("SELECT * FROM mood_entry WHERE user_id = :userId ORDER BY date DESC LIMIT :days")
    suspend fun getRecentEntries(userId: String, days: Int): List<MoodEntryEntity>

    /**
     * 插入或更新心情记录（同一天的记录会覆盖）
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateEntry(entry: MoodEntryEntity)

    /**
     * 删除指定记录
     */
    @Query("DELETE FROM mood_entry WHERE entry_id = :entryId")
    suspend fun deleteEntry(entryId: String)

    /**
     * 获取指定用户的心情记录总天数
     */
    @Query("SELECT COUNT(*) FROM mood_entry WHERE user_id = :userId")
    suspend fun getEntryCount(userId: String): Int

    /**
     * 获取指定用户在日期范围内的平均心情分数
     */
    @Query("SELECT AVG(mood_score) FROM mood_entry WHERE user_id = :userId AND date >= :startDate AND date <= :endDate")
    suspend fun getAverageMoodScore(userId: String, startDate: String, endDate: String): Float?

    /**
     * 获取出现频率最高的心情标签
     */
    @Query("SELECT mood_label AS moodLabel, COUNT(*) AS cnt FROM mood_entry WHERE user_id = :userId GROUP BY mood_label ORDER BY cnt DESC LIMIT 1")
    suspend fun getMostFrequentMood(userId: String): MoodFrequency?
}

/**
 * 心情频率统计结果
 */
data class MoodFrequency(
    val moodLabel: String,
    val cnt: Int
)
