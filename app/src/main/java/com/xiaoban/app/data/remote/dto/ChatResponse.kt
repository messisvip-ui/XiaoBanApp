package com.xiaoban.app.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * OpenAI 兼容格式的对话响应体
 *
 * 用于非流式（非 SSE）请求的完整响应。
 * 包含模型生成的回复内容以及 token 使用情况。
 *
 * @property id 请求唯一标识符
 * @property choices 回复选项列表（通常只有一个元素）
 * @property usage token 使用统计信息
 * @property model 实际使用的模型名称
 * @property created 请求创建的时间戳（Unix 秒）
 */
data class ChatResponse(
    @SerializedName("id")
    val id: String,

    @SerializedName("choices")
    val choices: List<Choice>,

    @SerializedName("usage")
    val usage: Usage? = null,

    @SerializedName("model")
    val model: String? = null,

    @SerializedName("created")
    val created: Long? = null
) {
    /**
     * 获取首个回复的消息内容
     *
     * @return 第一条回复的消息文本，如果没有则返回 null
     */
    fun firstContent(): String? = choices.firstOrNull()?.message?.content

    /**
     * 获取首个回复的完成原因
     *
     * @return 完成原因字符串，如 "stop"（正常结束）、"length"（达到长度限制）等
     */
    fun firstFinishReason(): String? = choices.firstOrNull()?.finishReason
}

/**
 * 回复选项
 *
 * @property index 选项索引（多回复时区分）
 * @property message 回复消息，包含角色和内容
 * @property finishReason 完成原因：stop（正常结束）、length（长度截断）、content_filter（内容过滤）
 */
data class Choice(
    @SerializedName("index")
    val index: Int,

    @SerializedName("message")
    val message: ResponseMessage,

    @SerializedName("finish_reason")
    val finishReason: String? = null
)

/**
 * 响应消息实体
 *
 * @property role 消息角色（通常为 "assistant"）
 * @property content 消息文本内容
 */
data class ResponseMessage(
    @SerializedName("role")
    val role: String,

    @SerializedName("content")
    val content: String
)

/**
 * Token 使用统计
 *
 * 记录本次请求消耗的 token 数量，用于计费和用量监控。
 *
 * @property promptTokens 输入（prompt）消耗的 token 数
 * @property completionTokens 输出（completion）消耗的 token 数
 * @property totalTokens 总消耗 token 数
 */
data class Usage(
    @SerializedName("prompt_tokens")
    val promptTokens: Int,

    @SerializedName("completion_tokens")
    val completionTokens: Int,

    @SerializedName("total_tokens")
    val totalTokens: Int
)
