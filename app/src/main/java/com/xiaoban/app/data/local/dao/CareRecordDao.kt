package com.xiaoban.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.xiaoban.app.data.local.entity.CareRecordEntity
import kotlinx.coroutines.flow.Flow

/**
 * 关怀记录 DAO
 * 提供关怀行为的记录、查询、连续打卡统计等功能
 */
@Dao
interface CareRecordDao {

    /**
     * 获取指定宠物的所有关怀记录（按时间倒序）
     */
    @Query("SELECT * FROM care_record WHERE pet_id = :petId ORDER BY completed_at DESC")
    fun getRecordsByPetId(petId: String): Flow<List<CareRecordEntity>>

    /**
     * 获取指定用户在某天的所有关怀记录
     * @param date 当天 00:00:00 的时间戳（毫秒）
     */
    @Query("SELECT * FROM care_record WHERE user_id = :userId AND completed_at >= :date AND completed_at < :date + 86400000 ORDER BY completed_at DESC")
    fun getRecordsByUserIdAndDate(userId: String, date: Long): Flow<List<CareRecordEntity>>

    /**
     * 获取指定用户某类型的所有关怀记录
     */
    @Query("SELECT * FROM care_record WHERE user_id = :userId AND type = :type ORDER BY completed_at DESC")
    fun getRecordsByType(userId: String, type: String): Flow<List<CareRecordEntity>>

    /**
     * 计算某类型关怀行为的连续打卡天数
     * 使用 SQLite 递归 CTE 计算从今天起向前连续有记录的天数
     */
    @Query("""
        WITH RECURSIVE streak AS (
            SELECT date(completed_at / 1000, 'unixepoch', 'localtime') AS d
            FROM care_record
            WHERE user_id = :userId AND type = :type
            GROUP BY d
            HAVING d = date('now', 'localtime')
            UNION ALL
            SELECT date(completed_at / 1000, 'unixepoch', 'localtime') AS d
            FROM care_record
            WHERE user_id = :userId AND type = :type
            GROUP BY d
            HAVING d = date(streak.d, '-1 day')
        )
        SELECT COUNT(*) FROM streak
    """)
    suspend fun getStreakCount(userId: String, type: String): Int

    /**
     * 获取某类型关怀行为的总次数
     */
    @Query("SELECT COUNT(*) FROM care_record WHERE user_id = :userId AND type = :type")
    suspend fun getTotalCount(userId: String, type: String): Int

    /**
     * 获取今天的关怀记录数量
     */
    @Query("SELECT COUNT(*) FROM care_record WHERE user_id = :userId AND completed_at >= :startOfDay")
    suspend fun getTodayCount(userId: String, startOfDay: Long): Int

    /**
     * 插入一条关怀记录
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: CareRecordEntity)

    /**
     * 批量插入关怀记录
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecords(records: List<CareRecordEntity>)

    /**
     * 删除指定记录
     */
    @Query("DELETE FROM care_record WHERE record_id = :recordId")
    suspend fun deleteRecord(recordId: String)

    /**
     * 获取指定用户所有关怀记录（按时间倒序）
     */
    @Query("SELECT * FROM care_record WHERE user_id = :userId ORDER BY completed_at DESC")
    fun getAllRecordsByUserId(userId: String): Flow<List<CareRecordEntity>>
}
