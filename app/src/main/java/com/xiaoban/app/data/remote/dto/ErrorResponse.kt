package com.xiaoban.app.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * API 错误响应体
 *
 * 当 API 请求失败时（HTTP 状态码非 2xx），服务端返回的错误信息结构。
 * 兼容 OpenAI 标准的 error 格式。
 *
 * @property error 错误详情
 */
data class ErrorResponse(
    @SerializedName("error")
    val error: ErrorDetail
)

/**
 * 错误详情
 *
 * @property message 人类可读的错误描述信息
 * @property type 错误类型，如 "invalid_request_error"、"authentication_error"、"rate_limit_error" 等
 * @property code 错误码，部分提供商使用，如 "invalid_api_key"、"model_not_found" 等
 * @property param 引发错误的参数名（可选），帮助定位具体哪个参数有问题
 */
data class ErrorDetail(
    @SerializedName("message")
    val message: String,

    @SerializedName("type")
    val type: String? = null,

    @SerializedName("code")
    val code: String? = null,

    @SerializedName("param")
    val param: String? = null
) {
    /**
     * 判断是否为认证错误（API Key 无效或过期）
     */
    fun isAuthError(): Boolean =
        type == "authentication_error" || code == "invalid_api_key"

    /**
     * 判断是否为频率限制错误
     */
    fun isRateLimitError(): Boolean =
        type == "rate_limit_error" || code == "rate_limit_exceeded"

    /**
     * 判断是否为余额不足错误
     */
    fun isInsufficientBalanceError(): Boolean =
        code == "insufficient_quota" || code == "insufficient_balance"

    /**
     * 获取用户友好的错误提示信息
     *
     * @return 中文友好提示，用于在 UI 上展示
     */
    fun userFriendlyMessage(): String = when {
        isAuthError() -> "API Key 无效或已过期，请在设置中检查并更新"
        isRateLimitError() -> "请求频率过高，请稍后再试"
        isInsufficientBalanceError() -> "API 额度不足，请充值后重试"
        type == "invalid_request_error" -> "请求参数有误：$message"
        type == "server_error" -> "服务器暂时不可用，请稍后重试"
        else -> "请求失败：$message"
    }
}
