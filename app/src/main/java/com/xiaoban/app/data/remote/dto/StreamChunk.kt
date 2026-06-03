package com.xiaoban.app.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * SSE 流式响应的单个 Chunk
 *
 * 流式模式下，服务端会持续推送多个 StreamChunk，
 * 每个 chunk 包含增量文本（delta），需要在客户端拼接得到完整回复。
 *
 * @property id 请求唯一标识符（每个 chunk 相同）
 * @property choices 流式选项列表
 * @property model 实际使用的模型名称
 * @property created 请求创建的时间戳（Unix 秒）
 */
data class StreamChunk(
    @SerializedName("id")
    val id: String,

    @SerializedName("choices")
    val choices: List<StreamChoice>,

    @SerializedName("model")
    val model: String? = null,

    @SerializedName("created")
    val created: Long? = null
) {
    /**
     * 获取首个选项的增量内容
     *
     * @return 增量文本，如果该 chunk 无文本内容则返回 null
     */
    fun deltaContent(): String? = choices.firstOrNull()?.delta?.content

    /**
     * 判断流是否已结束
     *
     * @return true 表示当前 chunk 是最后一个（finish_reason 不为 null）
     */
    fun isFinished(): Boolean = choices.firstOrNull()?.finishReason != null
}

/**
 * 流式选项
 *
 * @property index 选项索引
 * @property delta 增量消息内容，包含可选的 role 和 content
 * @property finishReason 完成原因，非 null 表示流结束
 */
data class StreamChoice(
    @SerializedName("index")
    val index: Int,

    @SerializedName("delta")
    val delta: Delta,

    @SerializedName("finish_reason")
    val finishReason: String? = null
)

/**
 * 增量消息内容
 *
 * 流式响应中每个 chunk 携带的增量部分。
 * 第一个 chunk 通常只包含 role，后续 chunk 包含 content 片段。
 *
 * @property role 消息角色（通常只在第一个 chunk 中出现，值为 "assistant"）
 * @property content 增量文本内容（后续 chunk 中逐字/逐句推送）
 */
data class Delta(
    @SerializedName("role")
    val role: String? = null,

    @SerializedName("content")
    val content: String? = null
)
