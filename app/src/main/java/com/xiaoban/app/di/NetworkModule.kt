package com.xiaoban.app.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.xiaoban.app.remote.interceptor.AuthInterceptor
import com.xiaoban.app.remote.interceptor.LoggingInterceptor
import com.xiaoban.app.remote.AiApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

/**
 * 网络层依赖注入模块
 *
 * 提供 OkHttp、Retrofit、Gson、AiApiService 等网络相关依赖。
 * 支持 DeepSeek 及其他兼容 OpenAI Chat Completions 协议的模型服务。
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /** 连接超时（秒） */
    private const val CONNECT_TIMEOUT = 30L

    /** 读取超时（秒）—— 流式对话需要较长超时 */
    private const val READ_TIMEOUT = 120L

    /** 写入超时（秒） */
    private const val WRITE_TIMEOUT = 30L

    /**
     * 提供 Gson 实例
     */
    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .create()
    }

    /**
     * 提供 OkHttp 客户端
     *
     * 配置：
     * - AuthInterceptor：自动注入 Authorization 头
     * - LoggingInterceptor：开发阶段请求/响应日志
     * - 连接/读写超时设置
     */
    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
        loggingInterceptor: LoggingInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(CONNECT_TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(READ_TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(WRITE_TIMEOUT, TimeUnit.SECONDS)
            .build()
    }

    /**
     * 提供 Retrofit 实例
     *
     * Base URL 从 SharedPreferences 读取（通过 AppModule），
     * 默认指向 DeepSeek 官方 API。
     */
    @Provides
    @Singleton
    fun provideRetrofit(
        @Named("base_url") baseUrl: String,
        okHttpClient: OkHttpClient,
        gson: Gson
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    /**
     * 提供 AI API Service 接口实现
     */
    @Provides
    @Singleton
    fun provideAiApiService(retrofit: Retrofit): AiApiService {
        return retrofit.create(AiApiService::class.java)
    }
}
