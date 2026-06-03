package com.xiaoban.app.remote.interceptor

import android.content.SharedPreferences
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

/**
 * OkHttp 认证拦截器
 *
 * 在每个请求的 Header 中自动注入 Authorization 字段，
 * 用于对大模型 API 进行身份认证。
 *
 * API Key 通过 Hilt 依赖注入提供，使用 @Named 注解区分不同配置。
 *
 * 使用方式（在 Hilt Module 中配置）：
 * ```kotlin
 * @Provides
 * @Singleton
 * @Named("api_key")
 * fun provideApiKey(dataStore: AppDataStore): String {
 *     return runBlocking { dataStore.getApiKey() }
 * }
 *
 * @Provides
 * @Singleton
 * fun provideAuthInterceptor(@Named("api_key") apiKey: String): AuthInterceptor {
 *     return AuthInterceptor(apiKey)
 * }
 * ```
 *
 * @property prefs 应用设置，用于实时读取 API Key
 */
class AuthInterceptor @Inject constructor(
    private val prefs: SharedPreferences
) : Interceptor {

    /**
     * 拦截请求并添加认证头
     *
     * 如果 apiKey 为空，则跳过认证头注入（便于开发调试阶段使用）。
     *
     * @param chain OkHttp 拦截器链
     * @return 添加了 Authorization 头的响应
     */
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val apiKey = prefs.getString("api_key", "").orEmpty().trim()

        // 如果 API Key 为空，直接放行（方便本地调试）
        if (apiKey.isBlank()) {
            return chain.proceed(originalRequest)
        }

        // 构建新请求，添加 Authorization 请求头
        val authenticatedRequest = originalRequest.newBuilder()
            .header("Authorization", "Bearer $apiKey")
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")
            .build()

        return chain.proceed(authenticatedRequest)
    }
}
