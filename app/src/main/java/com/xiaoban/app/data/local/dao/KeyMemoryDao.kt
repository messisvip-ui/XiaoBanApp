package com.xiaoban.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.xiaoban.app.data.local.entity.KeyMemoryEntity
import kotlinx.coroutines.flow.Flow

/**
 * 关键记忆 DAO（长期记忆）
 * 管理 AI 从对话中提取的重要信息，支持检索和引用追踪
 */
@Dao
interface KeyMemoryDao {

    /**
     * 获取指定用户的所有关键记忆（Flow 响应式监听，按创建时间倒序）
     */
    @Query("SELECT * FROM key_memory WHERE user_id = :userId ORDER BY created_at DESC")
    fun getMemoriesByUserId(userId: String): Flow<List<KeyMemoryEntity>>

    /**
     * 获取指定用户某类别的关键记忆
     */
    @Query("SELECT * FROM key_memory WHERE user_id = :userId AND category = :category ORDER BY created_at DESC")
    suspend fun getMemoriesByCategory(userId: String, category: String): List<KeyMemoryEntity>

    /**
     * 获取最相关的关键记忆（按重要度排序，用于构建 AI 上下文）
     * @param limit 返回的记忆条数上限
     */
    @Query("SELECT * FROM key_memory WHERE user_id = :userId ORDER BY importance DESC, last_accessed_at DESC LIMIT :limit")
    suspend fun getRelevantMemories(userId: String, limit: Int): List<KeyMemoryEntity>

    /**
     * 根据关键词搜索记忆标题和内容（简单全文搜索）
     */
    @Query("SELECT * FROM key_memory WHERE user_id = :userId AND (title LIKE '%' || :keyword || '%' OR content LIKE '%' || :keyword || '%') ORDER BY importance DESC LIMIT :limit")
    suspend fun searchMemories(userId: String, keyword: String, limit: Int = 10): List<KeyMemoryEntity>

    /**
     * 插入一条关键记忆
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemory(memory: KeyMemoryEntity)

    /**
     * 更新关键记忆内容
     */
    @Update
    suspend fun updateMemory(memory: KeyMemoryEntity)

    /**
     * 更新记忆的最后访问时间（被 AI 引用时调用）
     */
    @Query("UPDATE key_memory SET last_accessed_at = :timestamp WHERE memory_id = :memoryId")
    suspend fun updateLastAccessed(memoryId: String, timestamp: Long)

    /**
     * 批量更新多条记忆的最后访问时间
     */
    @Query("UPDATE key_memory SET last_accessed_at = :timestamp WHERE memory_id IN (:memoryIds)")
    suspend fun updateLastAccessedBatch(memoryIds: List<String>, timestamp: Long)

    /**
     * 删除指定记忆
     */
    @Query("DELETE FROM key_memory WHERE memory_id = :memoryId")
    suspend fun deleteMemory(memoryId: String)

    /**
     * 删除指定用户的所有记忆（注销账号时使用）
     */
    @Query("DELETE FROM key_memory WHERE user_id = :userId")
    suspend fun deleteAllMemories(userId: String)

    /**
     * 获取指定用户的记忆总数
     */
    @Query("SELECT COUNT(*) FROM key_memory WHERE user_id = :userId")
    suspend fun getMemoryCount(userId: String): Int

    /**
     * 获取指定用户各类别的记忆数量统计
     */
    @Query("SELECT category, COUNT(*) as count FROM key_memory WHERE user_id = :userId GROUP BY category")
    suspend fun getMemoryCountByCategory(userId: String): List<CategoryCount>
}

/**
 * 分类统计结果
 */
data class CategoryCount(
    val category: String,
    val count: Int
)
