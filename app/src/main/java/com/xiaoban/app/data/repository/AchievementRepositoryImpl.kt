package com.xiaoban.app.data.repository

import android.util.Log
import com.xiaoban.app.data.local.dao.AchievementDao
import com.xiaoban.app.data.local.dao.CareRecordDao
import com.xiaoban.app.data.local.entity.AchievementEntity
import com.xiaoban.app.domain.model.AchievementInfo
import com.xiaoban.app.domain.repository.IAchievementRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 成就仓库实现（Data 层）
 *
 * 协调 [AchievementDao] 和 [CareRecordDao] 完成成就系统的
 * 查询、进度更新和自动解锁操作。
 *
 * 成就条件类型说明：
 * - streak_water / streak_overall：连续打卡天数类型
 * - total_water / total_exercise / total_chat：累计次数类型
 * - pet_level：宠物等级类型
 *
 * 包含 Entity <-> Domain Model 的转换扩展函数。
 */
@Singleton
class AchievementRepositoryImpl @Inject constructor(
    private val achievementDao: AchievementDao,
    private val careRecordDao: CareRecordDao
) : IAchievementRepository {

    // ========================================================================
    // 常量定义
    // ========================================================================

    companion object {
        private const val TAG = "AchievementRepository"

        /**
         * 条件类型到关怀类型的映射表
         *
         * 用于将成就的 conditionType 映射到 CareRecordDao 中使用的 type 参数，
         * 以查询对应的连续打卡天数或累计次数。
         */
        private val CONDITION_TO_CARE_TYPE = mapOf(
            "streak_water" to "water",
            "streak_overall" to "",      // 空字符串表示所有类型
            "total_water" to "water",
            "total_exercise" to "exercise",
            "total_chat" to "chat"
        )
    }

    // ========================================================================
    // 当前用户 ID
    // ========================================================================

    private fun currentUserId(): String = "default_user"

    // ========================================================================
    // IAchievementRepository 接口实现
    // ========================================================================

    /**
     * 获取所有成就列表（响应式监听）
     *
     * 包含已解锁和未解锁的全部成就。
     * 已解锁的排在前面（is_unlocked DESC），未解锁的按 ID 排列。
     */
    override fun getAchievements(): Flow<List<AchievementInfo>> {
        return achievementDao.getAchievementsByUserId(currentUserId())
            .map { entities -> entities.map { it.toDomain() } }
    }

    /**
     * 获取已解锁的成就列表（响应式监听）
     *
     * 仅返回已解锁的成就，按解锁时间倒序排列。
     * 注意：DAO 返回的是 List 而非 Flow，此处使用 Flow 构建器包装，
     * 以便在上层统一使用 Flow 响应式监听模式。
     */
    override fun getUnlockedAchievements(): Flow<List<AchievementInfo>> {
        // 使用全局成就列表 Flow 来监听变化，过滤出已解锁的成就
        return achievementDao.getAchievementsByUserId(currentUserId())
            .map { entities ->
                entities
                    .filter { it.isUnlocked }
                    .sortedByDescending { it.unlockedAt }
                    .map { it.toDomain() }
            }
    }

    /**
     * 检查并解锁成就
     *
     * 完整流程：
     * 1. 查询该条件类型下所有未解锁的成就
     * 2. 更新进度值（批量更新，只更新进度低于当前值的成就）
     * 3. 逐个检查是否已达到解锁条件
     * 4. 满足条件则解锁成就并记录解锁时间
     *
     * 该方法在每次完成关怀行为后由 PetRepository 调用，
     * 传入最新的进度值进行判定。
     *
     * @param userId 用户 ID
     * @param type 条件类型
     * @param currentValue 当前最新进度值
     */
    override suspend fun checkAndUnlock(userId: String, type: String, currentValue: Int) {
        // 获取该条件类型下所有成就
        val achievements = achievementDao.getAchievementsByConditionType(userId, type)

        if (achievements.isEmpty()) {
            Log.d(TAG, "无 $type 类型的成就")
            return
        }

        // 批量更新进度（只更新未解锁且进度低于当前值的成就）
        achievementDao.updateProgressByConditionType(userId, type, currentValue)

        // 逐个检查是否需要解锁
        val now = System.currentTimeMillis()
        for (achievement in achievements) {
            if (achievement.isUnlocked) continue  // 已解锁，跳过

            if (currentValue >= achievement.targetValue) {
                // 满足解锁条件，执行解锁
                achievementDao.unlockAchievement(
                    achievementId = achievement.achievementId,
                    unlockedAt = now
                )
                Log.i(TAG, "解锁成就: ${achievement.title} (条件: $type >= ${achievement.targetValue})")
            }
        }
    }

    /**
     * 获取某类型的连续打卡天数
     *
     * 根据条件类型映射到对应的关怀类型，然后调用 CareRecordDao 的
     * 连续打卡天数查询方法。
     *
     * 对于 "streak_overall" 类型，计算所有关怀类型的连续打卡天数
     * （取任意一天有至少一条记录即算打卡）。
     *
     * @param type 关怀类型：water/walk/eye_rest/exercise 等
     * @return 连续打卡天数
     */
    override suspend fun getStreakCount(type: String): Int {
        return calculateStreak(currentUserId(), type)
    }

    /**
     * 获取某类型关怀行为的总次数
     *
     * @param type 关怀类型：water/walk/eye_rest/exercise 等
     * @return 累计总次数
     */
    override suspend fun getTotalCount(type: String): Int {
        return careRecordDao.getTotalCount(currentUserId(), type)
    }

    // ========================================================================
    // 连续打卡天数计算（替代 Room 不支持的递归 CTE）
    // ========================================================================

    private suspend fun calculateStreak(userId: String, type: String): Int {
        val thirtyDaysAgo = System.currentTimeMillis() - 30L * 86_400_000L
        val dates = careRecordDao.getRecentDistinctDates(userId, type, thirtyDaysAgo)
        if (dates.isEmpty()) return 0

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        val today = sdf.format(cal.time)

        if (dates.first() != today) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }

        var streak = 0
        for (dateStr in dates) {
            val expected = sdf.format(cal.time)
            if (dateStr == expected) {
                streak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            } else if (dateStr < expected) {
                break
            }
        }
        return streak
    }

    // ========================================================================
    // Entity <-> Domain Model 转换扩展函数
    // ========================================================================

    /**
     * 将 [AchievementEntity]（数据库实体）转换为 [AchievementInfo]（Domain 模型）
     */
    private fun AchievementEntity.toDomain(): AchievementInfo = AchievementInfo(
        achievementId = achievementId,
        userId = userId,
        title = title,
        description = description,
        iconRes = iconRes,
        conditionType = conditionType,
        targetValue = targetValue,
        currentValue = currentValue,
        isUnlocked = isUnlocked,
        unlockedAt = unlockedAt
    )

    /**
     * 将 [AchievementInfo]（Domain 模型）转换为 [AchievementEntity]（数据库实体）
     */
    private fun AchievementInfo.toEntity(): AchievementEntity = AchievementEntity(
        achievementId = achievementId,
        userId = userId,
        title = title,
        description = description,
        iconRes = iconRes,
        conditionType = conditionType,
        targetValue = targetValue,
        currentValue = currentValue,
        isUnlocked = isUnlocked,
        unlockedAt = unlockedAt
    )
}
