package com.xiaoban.app.di

import android.content.Context
import android.content.SharedPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

/**
 * 应用级通用依赖注入模块
 *
 * 提供 Application Context、SharedPreferences 等全局单例。
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /**
     * 提供 SharedPreferences 实例
     *
     * 用于存储用户设置（API Key、API 地址、模型选择等）。
     * Phase B 后期可迁移到 DataStore，当前 MVP 使用 SharedPreferences 足够。
     */
    @Provides
    @Singleton
    fun provideSharedPreferences(
        @ApplicationContext context: Context
    ): SharedPreferences {
        return context.getSharedPreferences("xiaoban_prefs", Context.MODE_PRIVATE)
    }

    /**
     * 提供 DeepSeek API Key
     *
     * 从 SharedPreferences 读取，默认为空字符串（调试模式）。
     * 用户可在「我的 → AI 设置」页面中修改。
     */
    @Provides
    @Singleton
    @Named("api_key")
    fun provideApiKey(prefs: SharedPreferences): String {
        return prefs.getString("api_key", "") ?: ""
    }

    /**
     * 提供 DeepSeek API Base URL
     *
     * 从 SharedPreferences 读取，默认为 DeepSeek 官方地址。
     * 支持用户自定义（例如切换到本地 Ollama 或其他兼容服务）。
     */
    @Provides
    @Singleton
    @Named("base_url")
    fun provideBaseUrl(prefs: SharedPreferences): String {
        return prefs.getString("base_url", "https://api.deepseek.com/") ?: "https://api.deepseek.com/"
    }

    /**
     * 提供模型名称
     *
     * 从 SharedPreferences 读取，默认为 deepseek-v4-flash。
     */
    @Provides
    @Singleton
    @Named("model_name")
    fun provideModelName(prefs: SharedPreferences): String {
        return prefs.getString("model_name", "deepseek-v4-flash") ?: "deepseek-v4-flash"
    }
}
