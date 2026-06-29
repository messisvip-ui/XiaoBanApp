package com.xiaoban.app.domain.model

data class MbtiQuestion(
    val id: Int,
    val text: String,
    val dimension: String,
    val optionA: String,
    val optionB: String
)

data class MbtiResult(
    val type: String,
    val nickname: String,
    val description: String,
    val recommendedPets: List<String>,
    val toneStyle: String,
    val toneDescription: String
)

/**
 * 宠物人格向量（6维，0.0~1.0）
 * 用于定义宠物的核心性格特征，作为AI对话的基础调性。
 */
data class PetPersonalityVector(
    val warmth: Float = 0.5f,        // 温暖程度
    val energy: Float = 0.5f,        // 精力水平
    val independence: Float = 0.5f,  // 独立性
    val playfulness: Float = 0.5f,   // 玩趣程度
    val calmness: Float = 0.5f,      // 冷静程度
    val empathy: Float = 0.5f        // 共情能力
)

/**
 * 宠物兼容性画像
 * 描述某MBTI类型对应的推荐宠物及其匹配逻辑。
 * 全程离线可用（硬编码），不依赖AI API。
 *
 * @property species 推荐物种标识（cat/dog/rabbit/hamster/cactus/plant）
 * @property speciesChinese 中文物种名
 * @property recommendedName 推荐名字
 * @property petPersonality 宠物性格一句描述
 * @property complementaryTrait 互补特质：宠物平衡用户的什么
 * @property resonantTrait 共鸣特质：宠物和用户共享什么
 * @property matchReason 匹配原因：200字以内的人性化解释
 * @property personalityVector 宠物6维人格向量
 * @property toneStyle 对话风格标签
 * @property toneDescription 对话风格详细说明
 */
data class PetCompatibilityProfile(
    val species: String,
    val speciesChinese: String,
    val recommendedName: String,
    val petPersonality: String,
    val complementaryTrait: String,
    val resonantTrait: String,
    val matchReason: String,
    val personalityVector: PetPersonalityVector,
    val toneStyle: String,
    val toneDescription: String
)

object MbtiQuestions {
    val list = listOf(
        MbtiQuestion(1, "参加社交活动后，你通常感觉：", "E-I",
            "精力充沛，还想再聊一会儿",
            "精疲力竭，需要独处充电"),
        MbtiQuestion(2, "阅读一本书时，你更关注：", "S-N",
            "具体的故事情节和细节",
            "背后的隐喻和深层含义"),
        MbtiQuestion(3, "做重要决定时，你主要依靠：", "T-F",
            "逻辑分析和客观利弊",
            "内心感受和价值观"),
        MbtiQuestion(4, "对于日常安排，你更喜欢：", "J-P",
            "提前计划，按部就班",
            "灵活应变，随遇而安"),
        MbtiQuestion(5, "和新朋友相处时，你：", "E-I",
            "主动找话题，分享自己的故事",
            "安静聆听，等对方先开口"),
        MbtiQuestion(6, "解决问题时，你更信任：", "S-N",
            "过往经验和已验证的方法",
            "直觉和突然的灵感"),
        MbtiQuestion(7, "朋友向你倾诉烦恼时，你：", "T-F",
            "分析问题，给出解决方案",
            "先共情安慰，再慢慢梳理"),
        MbtiQuestion(8, "截止日期临近，你通常：", "J-P",
            "早已完成，最后只是复查",
            "最后一刻灵感爆发才完成"),
        MbtiQuestion(9, "周末休息时，你更喜欢：", "E-I",
            "约朋友聚会或出去玩",
            "一个人在家享受安静时光"),
        MbtiQuestion(10, "学习新技能时，你更偏向：", "S-N",
            "一步步按教程实操",
            "先理清概念再动手"),
        MbtiQuestion(11, "面对冲突时，你倾向于：", "T-F",
            "理性沟通，就事论事",
            "照顾对方情绪，避免伤害"),
        MbtiQuestion(12, "旅行规划你更倾向于：", "J-P",
            "提前做好详细攻略",
            "随性出发，走到哪算哪")
    )

    val dimensions = listOf("E-I", "S-N", "T-F", "J-P")
}
