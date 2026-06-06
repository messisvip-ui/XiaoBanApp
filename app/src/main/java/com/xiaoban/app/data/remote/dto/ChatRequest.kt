package com.xiaoban.app.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * OpenAI 兼容格式的对话请求体
 *
 * 用于向大模型 API 发送对话请求，兼容 OpenAI / DeepSeek 等标准格式。
 * 摘要生成、记忆提取等功能通过不同的 System Prompt 复用此请求体。
 *
 * @property model 使用的模型名称，如 "deepseek-v4-flash"、"gpt-4o" 等
 * @property messages 对话消息列表，包含 system / user / assistant 角色消息
 * @property temperature 采样温度，控制输出的随机性，范围 0~2，越低越确定性
 * @property maxTokens 单次回复最大 token 数，为 null 时使用模型默认值
 * @property topP 核采样概率，与 temperature 二选一使用
 * @property stream 是否启用流式输出（SSE），为 true 时需使用流式接口解析
 */
data class ChatRequest(
    @SerializedName("model")
    val model: String,

    @SerializedName("messages")
    val messages: List<Message>,

    @SerializedName("temperature")
    val temperature: Double? = 0.7,

    @SerializedName("max_tokens")
    val maxTokens: Int? = null,

    @SerializedName("top_p")
    val topP: Double? = null,

    @SerializedName("stream")
    val stream: Boolean = false
) {
    /**
     * 创建流式请求的副本
     *
     * @return stream 字段为 true 的新 ChatRequest 实例
     */
    fun toStreamRequest(): ChatRequest = copy(stream = true)

    /**
     * 创建非流式请求的副本
     *
     * @return stream 字段为 false 的新 ChatRequest 实例
     */
    fun toNonStreamRequest(): ChatRequest = copy(stream = false)

    companion object {
        /**
         * 快速构建一个普通对话请求
         *
         * @param model 模型名称
         * @param systemPrompt 系统提示词（人格设定）
         * @param userMessage 用户当前输入的消息
         * @param history 历史对话消息列表（不包含 system 消息）
         * @param temperature 采样温度
         * @param maxTokens 最大 token 数
         * @param stream 是否流式
         * @return 构建好的 ChatRequest
         */
        fun buildChat(
            model: String,
            systemPrompt: String,
            userMessage: String,
            history: List<Message> = emptyList(),
            temperature: Double = 0.7,
            maxTokens: Int? = null,
            stream: Boolean = false
        ): ChatRequest {
            val messages = buildList {
                add(Message(role = Role.SYSTEM, content = systemPrompt))
                addAll(history)
                add(Message(role = Role.USER, content = userMessage))
            }
            return ChatRequest(
                model = model,
                messages = messages,
                temperature = temperature,
                maxTokens = maxTokens,
                stream = stream
            )
        }

        /**
         * 快速构建一个摘要生成请求
         *
         * 通过特定的 System Prompt 让模型对对话内容进行摘要，
         * 用于会话列表中显示对话标题。
         *
         * @param model 模型名称
         * @param conversationMessages 需要摘要的对话消息列表
         * @param maxTokens 摘要最大 token 数，默认 200
         * @return 构建好的摘要 ChatRequest
         */
        fun buildSummary(
            model: String,
            conversationMessages: List<Message>,
            maxTokens: Int = 200
        ): ChatRequest {
            val summaryPrompt = """
                你是一个对话摘要助手。请根据以下对话内容，生成一个简短的中文摘要（不超过50字），
                用于作为该对话的标题。只输出摘要内容，不要加引号或其他格式。
            """.trimIndent()

            val messages = buildList {
                add(Message(role = Role.SYSTEM, content = summaryPrompt))
                addAll(conversationMessages)
            }
            return ChatRequest(
                model = model,
                messages = messages,
                temperature = 0.3,
                maxTokens = maxTokens,
                stream = false
            )
        }

        /**
         * 快速构建一个记忆提取请求
         *
         * 通过特定的 System Prompt 让模型从对话中提取关键记忆信息，
         * 以 JSON 格式输出，用于长期记忆存储。
         *
         * @param model 模型名称
         * @param conversationMessages 需要提取记忆的对话消息列表
         * @param maxTokens 记忆提取最大 token 数，默认 500
         * @return 构建好的记忆提取 ChatRequest
         */
        fun buildMemoryExtraction(
            model: String,
            conversationMessages: List<Message>,
            maxTokens: Int = 500
        ): ChatRequest {
            val memoryPrompt = """
                你是一个记忆提取助手。请从以下对话中提取用户的关键信息，以 JSON 数组格式输出。
                每条记忆包含以下字段：
                - "category": 记忆分类（如 "personal_info", "emotion", "preference", "experience", "relationship"）
                - "content": 记忆内容（简洁描述）
                - "importance": 重要程度（1-5，5为最重要）
                
                只输出 JSON 数组，不要有其他内容。如果没有值得记录的信息，输出空数组 []。
                
                示例输出：
                [
                  {"category": "emotion", "content": "用户最近因为班级纪律问题感到焦虑", "importance": 4},
                  {"category": "preference", "content": "用户喜欢通过写日记来释放情绪", "importance": 3}
                ]
            """.trimIndent()

            val messages = buildList {
                add(Message(role = Role.SYSTEM, content = memoryPrompt))
                addAll(conversationMessages)
            }
            return ChatRequest(
                model = model,
                messages = messages,
                temperature = 0.2,
                maxTokens = maxTokens,
                stream = false
            )
        }
    }
}

/**
 * 对话消息实体
 *
 * @property role 角色类型：system / user / assistant
 * @property content 消息文本内容
 */
data class Message(
    @SerializedName("role")
    val role: String,

    @SerializedName("content")
    val content: String
)

/**
 * 消息角色常量
 *
 * 定义三种标准角色类型，用于构建对话消息。
 */
object Role {
    /** 系统角色，用于设定 AI 的人格和行为规则 */
    const val SYSTEM = "system"

    /** 用户角色，表示用户发送的消息 */
    const val USER = "user"

    /** 助手角色，表示 AI 的回复消息 */
    const val ASSISTANT = "assistant"
}
