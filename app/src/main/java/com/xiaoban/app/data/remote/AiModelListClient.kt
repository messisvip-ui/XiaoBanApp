package com.xiaoban.app.remote

import com.google.gson.Gson
import com.xiaoban.app.domain.model.AiModelOption
import com.xiaoban.app.remote.dto.ModelListResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject

/**
 * 动态拉取模型列表。
 *
 * 这里不用全局 Retrofit，是为了使用设置页里尚未保存的 API Key 和接口地址。
 */
class AiModelListClient @Inject constructor(
    private val gson: Gson
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    suspend fun fetchModels(baseUrl: String, apiKey: String): List<AiModelOption> {
        return withContext(Dispatchers.IO) {
            val request = Request.Builder()
                .url(buildModelsUrl(baseUrl))
                .header("Authorization", "Bearer ${apiKey.trim()}")
                .header("Accept", "application/json")
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                val bodyText = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw IOException("HTTP ${response.code}: ${bodyText.take(120)}")
                }

                val parsed = gson.fromJson(bodyText, ModelListResponse::class.java)
                parsed.data
                    .mapNotNull { it.id?.trim()?.takeIf { id -> id.isNotBlank() } }
                    .distinct()
                    .sorted()
                    .map { AiModelOption.fromId(it) }
            }
        }
    }

    private fun buildModelsUrl(baseUrl: String): String {
        val root = baseUrl.trim().trimEnd('/')
        return if (root.endsWith("/v1", ignoreCase = true)) {
            "$root/models"
        } else {
            "$root/v1/models"
        }
    }
}
