package com.xiaoban.app.domain.repository

import com.xiaoban.app.domain.model.AchievementInfo
import kotlinx.coroutines.flow.Flow

/**
 * 成就仓库接口（Domain 层）
 *
 * 定义成就系统的数据操作契约，包括获取成就列表、检查解锁条件、
 * 查询连续打卡天数和累计次数等功能。
 *
 * 实现类 [AchievementRepositoryImpl] 负责协调 AchievementDao 和 CareRecordDao
 * 完成成就检查与解锁操作。
 */
interface IAchievementRepository {

    /**
     * 获取所有成就列表（响应式监听）
     *
     * 包含已解锁和未解锁的全部成就，适用于成就展示页面。
     * 已解锁的排在前面，未解锁的按 ID 排列。
     *
     * @return 成就列表的 Flow
     */
    fun getAchievements(): Flow<List<AchievementInfo>>

    /**
     * 获取已解锁的成就列表（响应式监听）
     *
     * 仅返回已解锁的成就，按解锁时间倒序排列。
     *
     * @return 已解锁成就列表的 Flow
     */
    fun getUnlockedAchievements(): Flow<List<AchievementInfo>>

    /**
     * 检查并解锁成就
     *
     * 根据指定的条件类型，查询当前进度值，并与所有该类型成就的目标值比较。
     * 如果当前值已达到或超过目标值，则自动解锁对应成就。
     *
     * 在每次完成关怀行为后调用，传入最新的进度值进行判定。
     *
     * @param userId 用户 ID
     * @param type 条件类型：streak_water/streak_overall/total_water/total_exercise/total_chat/pet_level
     * @param currentValue 当前最新进度值
     */
    suspend fun checkAndUnlock(userId: String, type: String, currentValue: Int)

    /**
     * 获取某类型的连续打卡天数
     *
     * 从今天起向前计算连续有记录的天数。
     * 例如连续浇水 5 天，则返回 5。
     *
     * @param type 关怀类型：water/walk/eye_rest/exercise 等
     * @return 连续打卡天数
     */
    suspend fun getStreakCount(type: String): Int

    /**
     * 获取某类型关怀行为的总次数
     *
     * @param type 关怀类型：water/walk/eye_rest/exercise 等
     * @return 累计总次数
     */
    suspend fun getTotalCount(type: String): Int
}
