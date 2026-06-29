package com.xiaoban.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.xiaoban.app.data.local.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

/**
 * 教师用户信息 DAO
 * 提供用户档案的增删改查操作
 */
@Dao
interface UserProfileDao {

    /**
     * 获取当前用户档案（Flow 响应式监听）
     * 应用中通常只有一个用户，因此返回第一条记录
     */
    @Query("SELECT * FROM user_profile LIMIT 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    /**
     * 插入或更新用户档案
     * 若 userId 已存在则替换（OnConflictStrategy.REPLACE）
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(profile: UserProfileEntity)

    /**
     * 更新用户档案（要求记录已存在，否则抛出异常）
     */
    @Update
    suspend fun updateProfile(profile: UserProfileEntity)

    /**
     * 根据 userId 获取用户档案（一次性查询）
     */
    @Query("SELECT * FROM user_profile WHERE user_id = :userId LIMIT 1")
    suspend fun getUserProfileById(userId: String): UserProfileEntity?

    /**
     * 更新用户压力来源
     */
    @Query("UPDATE user_profile SET stress_source = :stressSource, updated_at = :updatedAt WHERE user_id = :userId")
    suspend fun updateStressSource(userId: String, stressSource: String?, updatedAt: Long)

    /**
     * 更新用户沟通偏好
     */
    @Query("UPDATE user_profile SET preferred_communication = :preferredCommunication, updated_at = :updatedAt WHERE user_id = :userId")
    suspend fun updatePreferredCommunication(userId: String, preferredCommunication: String?, updatedAt: Long)

    /**
     * 更新用户MBTI人格类型
     */
    @Query("UPDATE user_profile SET mbti_type = :mbtiType, updated_at = :updatedAt WHERE user_id = :userId")
    suspend fun updateMbtiType(userId: String, mbtiType: String?, updatedAt: Long)

    /**
     * 删除用户档案（一般不使用，仅在注销账号时调用）
     */
    @Query("DELETE FROM user_profile WHERE user_id = :userId")
    suspend fun deleteUserProfile(userId: String)
}
