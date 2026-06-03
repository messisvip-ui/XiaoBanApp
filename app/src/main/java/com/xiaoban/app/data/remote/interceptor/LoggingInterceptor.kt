package com.xiaoban.app.remote.interceptor

import android.util.Log
import com.xiaoban.app.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response
import okhttp3.RequestBody
import okio.Buffer
import javax.inject.Inject

/**
 * OkHttp 日志拦截器（开发环境专用）
 *
 * 用于在开发阶段记录所有 API 请求和响应的详细信息，
 * 包含脱敏处理，避免在日志中泄露 API Key 等敏感信息。
 *
 * 记录内容包括：
 * - 请求方法、URL、请求体
 * - 响应状态码、响应体摘要
 * - 请求耗时
 *
 * 使用方式（在 Hilt Module 中配置）：
 * ```kotlin
 * @Provides
 * @Singleton
 * fun provideLoggingInterceptor(): LoggingInterceptor {
 *     return LoggingInterceptor(BuildConfig.DEBUG)
 * }
 * ```
 *
 * 是否启用日志输出由 BuildConfig.ENABLE_LOG 控制，生产环境会自动关闭。
 */
class LoggingInterceptor @Inject constructor() : Interceptor {

    companion object {
        private const val TAG = "XiaoBanApi"
        /** 脱敏占位符，替换敏感头信息的值 */
        private const val REDACTED = "***REDACTED***"
        /** 需要脱敏的请求头名称 */
        private val SENSITIVE_HEADERS = setOf("authorization", "api-key", "x-api-key")
        /** 响应体日志截取的最大字符数，避免日志过长 */
        private const val MAX_BODY_LOG_LENGTH = 2000
    }

    /**
     * 拦截并记录请求和响应信息
     *
     * @param chain OkHttp 拦截器链
     * @return 原始响应（不修改）
     */
    override fun intercept(chain: Interceptor.Chain): Response {
        // 未启用时直接放行，不记录任何日志
        if (!BuildConfig.ENABLE_LOG) {
            return chain.proceed(chain.request())
        }

        val request = chain.request()
        val startTime = System.currentTimeMillis()

        // 记录请求信息
        logRequest(request)

        // 执行请求
        val response: Response
        try {
            response = chain.proceed(request)
        } catch (e: Exception) {
            val duration = System.currentTimeMillis() - startTime
            Log.e(TAG, "╔══════════════════════════════════════")
            Log.e(TAG, "║ 请求失败 | 耗时: ${duration}ms")
            Log.e(TAG, "║ URL: ${request.url}")
            Log.e(TAG, "║ 异常: ${e.message}")
            Log.e(TAG, "╚══════════════════════════════════════")
            throw e
        }

        // 记录响应信息
        val duration = System.currentTimeMillis() - startTime
        logResponse(response, duration)

        return response
    }

    /**
     * 记录请求详情
     *
     * @param request OkHttp 请求对象
     */
    private fun logRequest(request: okhttp3.Request) {
        Log.d(TAG, "╔══════════════════════════════════════")
        Log.d(TAG, "║ --> ${request.method} ${request.url}")

        // 记录请求头（脱敏处理）
        request.headers.forEach { (name, value) ->
            val safeValue = if (name.lowercase() in SENSITIVE_HEADERS) REDACTED else value
            Log.d(TAG, "║ Header: $name: $safeValue")
        }

        // 记录请求体
        request.body?.let { body ->
            val bodyText = bodyToString(body)
            if (bodyText.isNotBlank()) {
                // 对请求体中的 API Key 字段进行脱敏
                val safeBody = sanitizeBody(bodyText)
                val truncated = if (safeBody.length > MAX_BODY_LOG_LENGTH) {
                    safeBody.take(MAX_BODY_LOG_LENGTH) + "...(truncated)"
                } else {
                    safeBody
                }
                Log.d(TAG, "║ Body: $truncated")
            }
        }

        Log.d(TAG, "║ --> END ${request.method}")
    }

    /**
     * 记录响应详情
     *
     * @param response OkHttp 响应对象
     * @param durationMs 请求耗时（毫秒）
     */
    private fun logResponse(response: Response, durationMs: Long) {
        val statusIcon = if (response.isSuccessful) "OK" else "FAIL"
        Log.d(TAG, "║ <-- $statusIcon ${response.code} ${response.message}")
        Log.d(TAG, "║ URL: ${response.request.url}")
        Log.d(TAG, "║ 耗时: ${durationMs}ms")

        // 记录响应头
        response.headers.forEach { (name, value) ->
            Log.d(TAG, "║ Response-Header: $name: $value")
        }

        // 记录响应体（不消耗原始 body）
        response.peekBody(MAX_BODY_LOG_LENGTH.toLong()).let { peekBody ->
            val bodyText = peekBody.string()
            val truncated = if (bodyText.length > MAX_BODY_LOG_LENGTH) {
                bodyText.take(MAX_BODY_LOG_LENGTH) + "...(truncated)"
            } else {
                bodyText
            }
            Log.d(TAG, "║ Response-Body: $truncated")
        }

        Log.d(TAG, "║ <-- END")
        Log.d(TAG, "╚══════════════════════════════════════")
    }

    /**
     * 将 RequestBody 转换为字符串
     *
     * @param body OkHttp RequestBody
     * @return 请求体文本内容
     */
    private fun bodyToString(body: RequestBody): String {
        return try {
            val buffer = Buffer()
            body.writeTo(buffer)
            buffer.readUtf8()
        } catch (e: Exception) {
            "(无法读取请求体: ${e.message})"
        }
    }

    /**
     * 对请求体进行脱敏处理
     *
     * 将可能包含 API Key 的字段值替换为占位符。
     *
     * @param body 原始请求体文本
     * @return 脱敏后的文本
     */
    private fun sanitizeBody(body: String): String {
        // 简单的正则替换，将 api_key 相关字段的值脱敏
        return body.replace(
            Regex("\"api_key\"\\s*:\\s*\"[^\"]*\""),
            "\"api_key\":\"$REDACTED\""
        ).replace(
            Regex("\"key\"\\s*:\\s*\"sk-[^\"]*\""),
            "\"key\":\"$REDACTED\""
        )
    }
}
