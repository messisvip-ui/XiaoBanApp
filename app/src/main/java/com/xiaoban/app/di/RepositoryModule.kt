package com.xiaoban.app.di

import com.xiaoban.app.data.repository.AchievementRepositoryImpl
import com.xiaoban.app.data.repository.ChatRepositoryImpl
import com.xiaoban.app.data.repository.MemoryRepositoryImpl
import com.xiaoban.app.data.repository.MoodRepositoryImpl
import com.xiaoban.app.data.repository.PetRepositoryImpl
import com.xiaoban.app.data.repository.UserRepositoryImpl
import com.xiaoban.app.domain.repository.IAchievementRepository
import com.xiaoban.app.domain.repository.IChatRepository
import com.xiaoban.app.domain.repository.IMemoryRepository
import com.xiaoban.app.domain.repository.IMoodRepository
import com.xiaoban.app.domain.repository.IPetRepository
import com.xiaoban.app.domain.repository.IUserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Repository 接口绑定模块
 *
 * 使用 @Binds 将 Domain 层的 Repository 接口绑定到 Data 层的实现类，
 * 实现依赖反转原则（DIP），使 ViewModel 只依赖接口而非具体实现。
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): IUserRepository

    @Binds
    @Singleton
    abstract fun bindPetRepository(impl: PetRepositoryImpl): IPetRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(impl: ChatRepositoryImpl): IChatRepository

    @Binds
    @Singleton
    abstract fun bindMemoryRepository(impl: MemoryRepositoryImpl): IMemoryRepository

    @Binds
    @Singleton
    abstract fun bindMoodRepository(impl: MoodRepositoryImpl): IMoodRepository

    @Binds
    @Singleton
    abstract fun bindAchievementRepository(impl: AchievementRepositoryImpl): IAchievementRepository
}
