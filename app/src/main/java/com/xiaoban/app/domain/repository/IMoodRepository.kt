package com.xiaoban.app.domain.repository

import com.xiaoban.app.domain.model.MoodRecord
import kotlinx.coroutines.flow.Flow

/**
 * 心情记录仓库接口（Domain 层）
 *
 * 定义心情打卡相关的数据操作契约，包括记录心情、按日期查询、
 * 获取趋势数据和删除记录等功能。
 *
 * 实现类 [MoodRepositoryImpl] 负责协调 MoodEntryDao 完成具体操作。
 */
interface IMoodRepository {

    /**
     * 记录心情打卡
     *
     * 插入一条新的心情记录。如果同一天已有记录，则覆盖更新
     * （通过 OnConflictStrategy.REPLACE 实现）。
     *
     * @param entry 心情记录数据
     */
    suspend fun recordMood(entry: MoodRecord)

    /**
     * 获取指定日期的心情记录
     *
     * 每天最多一条记录，如果该日期无记录则返回 null。
     *
     * @param date 日期，格式 "yyyy-MM-dd"
     * @return 该日期的心情记录，不存在时为 null
     */
    suspend fun getMoodByDate(date: String): MoodRecord?

    /**
     * 获取日期范围内的心情记录（响应式监听）
     *
     * 按日期升序返回，适用于心情趋势图表展示。
     *
     * @param startDate 起始日期 "yyyy-MM-dd"
     * @param endDate 结束日期 "yyyy-MM-dd"
     * @return 心情记录列表的 Flow
     */
    fun getMoodEntries(startDate: String, endDate: String): Flow<List<MoodRecord>>

    /**
     * 获取最近 N 天的心情分数列表
     *
     * 用于计算平均心情、趋势分析等场景。
     * 按日期倒序返回（最新的在前）。
     *
     * @param days 天数
     * @return 心情分数列表（1-6）
     */
    suspend fun getRecentMoodScores(days: Int): List<Int>

    /**
     * 删除指定心情记录
     *
     * @param entryId 记录 ID
     */
    suspend fun deleteMoodEntry(entryId: String)
}
