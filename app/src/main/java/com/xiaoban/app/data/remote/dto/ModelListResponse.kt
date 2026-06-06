package com.xiaoban.app.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * OpenAI 兼容格式的模型列表响应。
 */
data class ModelListResponse(
    @SerializedName("data")
    val data: List<ModelInfoDto> = emptyList()
)

data class ModelInfoDto(
    @SerializedName("id")
    val id: String? = null,

    @SerializedName("object")
    val objectType: String? = null,

    @SerializedName("owned_by")
    val ownedBy: String? = null
)
