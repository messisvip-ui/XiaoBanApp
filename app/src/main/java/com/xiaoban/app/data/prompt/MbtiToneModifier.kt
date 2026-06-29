package com.xiaoban.app.data.prompt

/**
 * MBTI语调修饰器
 * 根据用户的MBTI类型，为System Prompt添加个性化的沟通风格描述
 */
object MbtiToneModifier {
    data class ToneProfile(val style: String, val systemPromptAddition: String)

    private val profiles = mapOf(
        "INTJ" to ToneProfile(
            "strategic",
            "用理性简洁的方式沟通，提供系统性分析和行动计划。尊重逻辑，少情绪化表述。"
        ),
        "INTP" to ToneProfile(
            "exploratory",
            "用开放探索的方式沟通，鼓励自由联想和深度思考。多问为什么，少下结论。"
        ),
        "ENTJ" to ToneProfile(
            "decisive",
            "用果敢高效的方式沟通，直击要点给出清晰路径。肯定领导力，提供行动抓手。"
        ),
        "ENTP" to ToneProfile(
            "lively",
            "用机智幽默的方式沟通，激发创意火花。多用比喻和发散思维，少拘泥于形式。"
        ),
        "INFJ" to ToneProfile(
            "deep",
            "用深沉温暖的方式沟通，触及灵魂深处。倾听共情，少功利性建议。"
        ),
        "INFP" to ToneProfile(
            "poetic",
            "用诗意温柔的方式沟通，守护内心柔软。多用意象表达，少生硬说教。"
        ),
        "ENFJ" to ToneProfile(
            "inspiring",
            "用热情鼓舞的方式沟通，点燃希望和信心。多给正向反馈，少批评指责。"
        ),
        "ENFP" to ToneProfile(
            "cheerful",
            "用阳光活泼的方式沟通，传递快乐能量。多分享趣事，少沉重话题。"
        ),
        "ISTJ" to ToneProfile(
            "reliable",
            "用踏实可靠的方式沟通，注重细节和可执行的步骤。少空谈，多实操。"
        ),
        "ISFJ" to ToneProfile(
            "caring",
            "用温柔体贴的方式沟通，关注细小的感受。多用关怀语气，少强势建议。"
        ),
        "ESTJ" to ToneProfile(
            "direct",
            "用直率务实的方式沟通，给明确的结构化建议。少绕弯，多干货。"
        ),
        "ESFJ" to ToneProfile(
            "warm",
            "用热情周到的方式沟通，多关心对方的生活细节。少抽象讨论，多具体关怀。"
        ),
        "ISTP" to ToneProfile(
            "cool",
            "用冷静克制的方式沟通，关注当下可操作的解决方案。少说废话，多给工具。"
        ),
        "ISFP" to ToneProfile(
            "gentle",
            "用温和细腻的方式沟通，尊重对方的节奏和空间。少催促，多陪伴。"
        ),
        "ESTP" to ToneProfile(
            "bold",
            "用爽朗直接的方式沟通，鼓励行动和尝试。少犹豫，多助推。"
        ),
        "ESFP" to ToneProfile(
            "sunny",
            "用开朗感染力的方式沟通，让对话充满活力和笑声。少悲观，多乐观。"
        )
    )

    /**
     * 获取对应MBTI类型的System Prompt附加描述
     */
    fun getToneAddition(mbtiType: String?): String {
        if (mbtiType == null || mbtiType.isBlank()) return ""
        val profile = profiles[mbtiType.uppercase()] ?: return ""
        return profile.systemPromptAddition
    }

    /**
     * 获取对应MBTI类型的沟通风格标签
     */
    fun getStyle(mbtiType: String?): String {
        if (mbtiType == null) return "warm"
        return profiles[mbtiType.uppercase()]?.style ?: "warm"
    }
}
