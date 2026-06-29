package com.xiaoban.app.data.repository

import com.xiaoban.app.data.local.dao.MoodEntryDao
import com.xiaoban.app.data.local.dao.UserProfileDao
import com.xiaoban.app.data.local.entity.MoodEntryEntity
import com.xiaoban.app.data.local.entity.UserProfileEntity
import com.xiaoban.app.domain.model.MoodRecord
import com.xiaoban.app.domain.repository.IMoodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 心情记录仓库实现（Data 层）
 *
 * 协调 [MoodEntryDao] 完成心情打卡的录入、查询、趋势分析等操作。
 *
 * 包含 Entity <-> Domain Model 的转换扩展函数。
 *
 * 注意事项：
 * - triggers 字段在 Entity 中以逗号分隔的字符串存储，
 *   在 Domain Model 中以 List<String> 表示，转换时需处理拆分/合并逻辑。
 * - getMoodEntries 方法需要 userId，此处通过 [currentUserId] 获取。
 */
@Singleton
class MoodRepositoryImpl @Inject constructor(
    private val moodEntryDao: MoodEntryDao,
    private val userProfileDao: UserProfileDao
) : IMoodRepository {

    // ========================================================================
    // 常量定义
    // ========================================================================

    companion object {
        /** triggers 字段在数据库中的分隔符 */
        private const val TRIGGER_SEPARATOR = ","
    }

    // ========================================================================
    // 当前用户 ID
    // ========================================================================

    private fun currentUserId(): String = "default_user"

    private suspend fun ensureDefaultUserExists() {
        val userId = currentUserId()
        val existingUser = userProfileDao.getUserProfileById(userId)
        if (existingUser == null) {
            val now = System.currentTimeMillis()
            userProfileDao.insertOrUpdate(
                UserProfileEntity(
                    userId = userId,
                    name = "老师",
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
    }

    // ========================================================================
    // IMoodRepository 接口实现
    // ========================================================================

    /**
     * 记录心情打卡
     *
     * 将 Domain Model 转换为 Entity 后保存到数据库。
     * 同一天重复打卡会自动覆盖（OnConflictStrategy.REPLACE）。
     *
     * @param entry 心情记录数据
     */
    override suspend fun recordMood(entry: MoodRecord) {
        ensureDefaultUserExists()
        val entity = entry.toEntity()
        moodEntryDao.insertOrUpdateEntry(entity)
    }

    /**
     * 获取指定日期的心情记录
     *
     * @param date 日期，格式 "yyyy-MM-dd"
     * @return 该日期的心情记录，不存在时为 null
     */
    override suspend fun getMoodByDate(date: String): MoodRecord? {
        return moodEntryDao.getEntryByDate(currentUserId(), date)?.toDomain()
    }

    /**
     * 获取日期范围内的心情记录（响应式监听）
     *
     * 由于 DAO 层的 getEntriesByDateRange 是 suspend 函数而非 Flow，
     * 此处使用 kotlinx.coroutines.flow.flow 构建器包装为响应式流。
     * 当数据库内容变更时，需要在上层通过重新调用来刷新数据。
     *
     * @param startDate 起始日期 "yyyy-MM-dd"
     * @param endDate 结束日期 "yyyy-MM-dd"
     * @return 心情记录列表的 Flow
     */
    override fun getMoodEntries(startDate: String, endDate: String): Flow<List<MoodRecord>> {
        // 使用全局 Flow 监听（监听整个用户的心情记录变化），
        // 然后在 map 中按日期范围过滤
        return moodEntryDao.getEntriesByUserId(currentUserId())
            .map { allEntries ->
                allEntries
                    .filter { it.date >= startDate && it.date <= endDate }
                    .sortedBy { it.date }  // 按日期升序（用于趋势图）
                    .map { it.toDomain() }
            }
    }

    /**
     * 获取最近 N 天的心情分数列表
     *
     * @param days 天数
     * @return 心情分数列表（1-6），按日期倒序
     */
    override suspend fun getRecentMoodScores(days: Int): List<Int> {
        return moodEntryDao.getRecentMoodScores(currentUserId(), days)
    }

    /**
     * 删除指定心情记录
     *
     * @param entryId 记录 ID
     */
    override suspend fun deleteMoodEntry(entryId: String) {
        moodEntryDao.deleteEntry(entryId)
    }

    // ========================================================================
    // Entity <-> Domain Model 转换扩展函数
    // ========================================================================

    /**
     * 将 [MoodEntryEntity]（数据库实体）转换为 [MoodRecord]（Domain 模型）
     *
     * triggers 字段从逗号分隔字符串拆分为 List<String>。
     */
    private fun MoodEntryEntity.toDomain(): MoodRecord = MoodRecord(
        entryId = entryId,
        userId = userId,
        date = date,
        moodScore = moodScore,
        moodLabel = moodLabel,
        triggers = triggers?.split(TRIGGER_SEPARATOR)
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?: emptyList(),
        note = note,
        poemText = poemText,
        empathyText = empathyText,
        createdAt = createdAt
    )

    /**
     * 将 [MoodRecord]（Domain 模型）转换为 [MoodEntryEntity]（数据库实体）
     *
     * triggers 字段从 List<String> 合并为逗号分隔字符串。
     */
    private fun MoodRecord.toEntity(): MoodEntryEntity = MoodEntryEntity(
        entryId = entryId,
        userId = userId,
        date = date,
        moodScore = moodScore,
        moodLabel = moodLabel,
        triggers = triggers.joinToString(TRIGGER_SEPARATOR),
        note = note,
        poemText = poemText,
        empathyText = empathyText,
        createdAt = createdAt
    )
}
