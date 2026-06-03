package com.xiaoban.app.remote

import com.xiaoban.app.remote.dto.ChatRequest
import com.xiaoban.app.remote.dto.ChatResponse
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Streaming

/**
 * AI 大模型对话 API 接口
 *
 * 兼容 OpenAI Chat Completions 标准格式，同时支持 DeepSeek 等使用相同协议的模型服务。
 * 提供非流式（同步）和流式（SSE）两种调用方式。
 *
 * 摘要生成和记忆提取功能复用 chatCompletion 接口，
 * 通过构建不同的 System Prompt 来实现（参见 ChatRequest.Companion 中的工厂方法）。
 *
 * 使用示例：
 * ```kotlin
 * // 非流式对话
 * val response = apiService.chatCompletion(request)
 * val content = response.firstContent()
 *
 * // 流式对话（SSE）
 * val streamResponse = apiService.chatCompletionStream(request)
 * streamResponse.body()?.source()?.let { source ->
 *     // 手动逐行解析 SSE 数据
 * }
 *
 * // 摘要生成（复用 chatCompletion）
 * val summaryRequest = ChatRequest.buildSummary(model, messages)
 * val summaryResponse = apiService.chatCompletion(summaryRequest)
 *
 * // 记忆提取（复用 chatCompletion）
 * val memoryRequest = ChatRequest.buildMemoryExtraction(model, messages)
 * val memoryResponse = apiService.chatCompletion(memoryRequest)
 * ```
 */
interface AiApiService {

    /**
     * 非流式对话请求
     *
     * 发送完整的对话请求，等待模型生成完整回复后一次性返回。
     * 适用于摘要生成、记忆提取、以及不需要流式展示的短对话场景。
     *
     * @param request 对话请求体，stream 字段应为 false
     * @return 完整的对话响应，包含模型回复和 token 使用统计
     * @throws retrofit2.HttpException 当 HTTP 状态码非 2xx 时抛出
     * @throws java.io.IOException 当网络异常时抛出
     */
    @POST("v1/chat/completions")
    suspend fun chatCompletion(
        @Body request: ChatRequest
    ): ChatResponse

    /**
     * 流式对话请求（SSE）
     *
     * 以 Server-Sent Events 方式接收模型生成的内容。
     * 服务端会持续推送 StreamChunk，每个 chunk 包含增量文本，
     * 客户端需手动解析 SSE 格式并拼接得到完整回复。
     *
     * 返回 ResponseBody 而非具体类型，因为 SSE 是持续的数据流，
     * 需要在调用方使用 BufferedReader 逐行读取并解析。
     *
     * SSE 数据格式示例：
     * ```
     * data: {"id":"xxx","choices":[{"delta":{"content":"你"},"index":0}]}
     * data: {"id":"xxx","choices":[{"delta":{"content":"好"},"index":0}]}
     * data: [DONE]
     * ```
     *
     * @param request 对话请求体，stream 字段应为 true
     * @return Response 包裹的 ResponseBody，用于手动解析 SSE 流
     * @throws java.io.IOException 当网络异常时抛出
     */
    @Streaming
    @POST("v1/chat/completions")
    suspend fun chatCompletionStream(
        @Body request: ChatRequest
    ): Response<ResponseBody>
}
