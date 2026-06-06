package com.xiaoban.app.domain.model

/**
 * 可供用户选择的 AI 模型。
 */
data class AiModelOption(
    val id: String,
    val supportsText: Boolean = true,
    val supportsImage: Boolean = false,
    val supportsAudio: Boolean = false
) {
    val capabilityText: String
        get() = buildList {
            if (supportsText) add("文字")
            if (supportsImage) add("图片")
            if (supportsAudio) add("音频")
        }.joinToString(" / ")

    companion object {
        fun fromId(id: String): AiModelOption {
            val normalized = id.lowercase()
            val supportsImage = listOf(
                "vision",
                "visual",
                "vl",
                "gpt-4o",
                "omni",
                "image",
                "qwen-vl",
                "gemini",
                "claude-3"
            ).any { normalized.contains(it) }
            val supportsAudio = listOf(
                "audio",
                "realtime",
                "speech",
                "transcribe",
                "tts"
            ).any { normalized.contains(it) }

            return AiModelOption(
                id = id,
                supportsText = true,
                supportsImage = supportsImage,
                supportsAudio = supportsAudio
            )
        }
    }
}
