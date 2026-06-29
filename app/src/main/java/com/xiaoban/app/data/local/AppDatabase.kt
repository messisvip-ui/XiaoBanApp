package com.xiaoban.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import com.xiaoban.app.data.local.converters.DateConverters
import com.xiaoban.app.data.local.converters.ListConverters
import com.xiaoban.app.data.local.dao.AchievementDao
import com.xiaoban.app.data.local.dao.CareRecordDao
import com.xiaoban.app.data.local.dao.ChatMessageDao
import com.xiaoban.app.data.local.dao.ChatSummaryDao
import com.xiaoban.app.data.local.dao.KeyMemoryDao
import com.xiaoban.app.data.local.dao.MoodEntryDao
import com.xiaoban.app.data.local.dao.OfflinePresetDao
import com.xiaoban.app.data.local.dao.PetAccessoryDao
import com.xiaoban.app.data.local.dao.PetDao
import com.xiaoban.app.data.local.dao.UserProfileDao
import com.xiaoban.app.data.local.entity.AchievementEntity
import com.xiaoban.app.data.local.entity.CareRecordEntity
import com.xiaoban.app.data.local.entity.ChatMessageEntity
import com.xiaoban.app.data.local.entity.ChatSummaryEntity
import com.xiaoban.app.data.local.entity.KeyMemoryEntity
import com.xiaoban.app.data.local.entity.MoodEntryEntity
import com.xiaoban.app.data.local.entity.OfflinePresetEntity
import com.xiaoban.app.data.local.entity.PetAccessoryEntity
import com.xiaoban.app.data.local.entity.PetEntity
import com.xiaoban.app.data.local.entity.UserProfileEntity

/**
 * 小伴 App Room 数据库
 *
 * 包含 10 个数据表，涵盖教师心理疗愈助手的核心数据模型：
 * - user_profile: 教师用户信息
 * - pet: 虚拟宠物
 * - care_record: 关怀行为记录
 * - chat_message: 对话消息
 * - chat_summary: 对话摘要（中期记忆）
 * - key_memory: 关键记忆（长期记忆）
 * - mood_entry: 心情打卡记录
 * - achievement: 成就系统
 * - pet_accessory: 宠物装饰物
 * - offline_preset: 离线预设话语
 *
 * 迁移策略：开发阶段使用 fallbackToDestructiveMigration()，
 * 正式发布前需要添加正式的 Migration 对象。
 *
 * @version 5 成就系统 + 心情趋势图
 */
@Database(
    entities = [
        UserProfileEntity::class,
        PetEntity::class,
        CareRecordEntity::class,
        ChatMessageEntity::class,
        ChatSummaryEntity::class,
        KeyMemoryEntity::class,
        MoodEntryEntity::class,
        AchievementEntity::class,
        PetAccessoryEntity::class,
        OfflinePresetEntity::class
    ],
    version = 5,
    exportSchema = false  // TODO: 添加 Room Gradle 插件后改回 true，配置 room.schemaLocation
)
@TypeConverters(DateConverters::class, ListConverters::class)
abstract class AppDatabase : RoomDatabase() {

    /** 教师用户信息 DAO */
    abstract fun userProfileDao(): UserProfileDao

    /** 宠物 DAO */
    abstract fun petDao(): PetDao

    /** 关怀记录 DAO */
    abstract fun careRecordDao(): CareRecordDao

    /** 对话消息 DAO */
    abstract fun chatMessageDao(): ChatMessageDao

    /** 对话摘要 DAO（中期记忆） */
    abstract fun chatSummaryDao(): ChatSummaryDao

    /** 关键记忆 DAO（长期记忆） */
    abstract fun keyMemoryDao(): KeyMemoryDao

    /** 心情记录 DAO */
    abstract fun moodEntryDao(): MoodEntryDao

    /** 成就 DAO */
    abstract fun achievementDao(): AchievementDao

    /** 宠物装饰物 DAO */
    abstract fun petAccessoryDao(): PetAccessoryDao

    /** 离线预设话语 DAO */
    abstract fun offlinePresetDao(): OfflinePresetDao

    companion object {
        /**
         * 开发阶段的迁移策略：数据库版本变更时销毁并重建。
         * ⚠️ 正式发布前必须替换为正式 Migration 对象，避免用户数据丢失。
         */
        val DEVELOPMENT_MIGRATION_STRATEGY = "fallbackToDestructiveMigration"
    }
}
