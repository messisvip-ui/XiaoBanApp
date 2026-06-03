package com.xiaoban.app.di

import android.content.Context
import androidx.room.Room
import com.xiaoban.app.data.local.AppDatabase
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
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Room 数据库及 DAO 依赖注入模块
 *
 * 开发阶段使用 fallbackToDestructiveMigration()，
 * 数据库版本变更时自动销毁重建。正式发布前需替换为正式 Migration。
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    /**
     * 提供 Room 数据库单例
     *
     * 开发阶段启用 fallbackToDestructiveMigration，schema 变更时自动重建。
     */
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "xiaoban.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    // ========================================================================
    // DAO Providers
    // ========================================================================

    @Provides
    fun provideUserProfileDao(db: AppDatabase): UserProfileDao = db.userProfileDao()

    @Provides
    fun providePetDao(db: AppDatabase): PetDao = db.petDao()

    @Provides
    fun provideCareRecordDao(db: AppDatabase): CareRecordDao = db.careRecordDao()

    @Provides
    fun provideChatMessageDao(db: AppDatabase): ChatMessageDao = db.chatMessageDao()

    @Provides
    fun provideChatSummaryDao(db: AppDatabase): ChatSummaryDao = db.chatSummaryDao()

    @Provides
    fun provideKeyMemoryDao(db: AppDatabase): KeyMemoryDao = db.keyMemoryDao()

    @Provides
    fun provideMoodEntryDao(db: AppDatabase): MoodEntryDao = db.moodEntryDao()

    @Provides
    fun provideAchievementDao(db: AppDatabase): AchievementDao = db.achievementDao()

    @Provides
    fun providePetAccessoryDao(db: AppDatabase): PetAccessoryDao = db.petAccessoryDao()

    @Provides
    fun provideOfflinePresetDao(db: AppDatabase): OfflinePresetDao = db.offlinePresetDao()
}
