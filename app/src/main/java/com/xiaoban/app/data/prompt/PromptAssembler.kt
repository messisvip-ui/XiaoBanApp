package com.xiaoban.app.data.prompt

import android.content.Context
import android.util.Log
import com.xiaoban.app.domain.model.ChatSummaryInfo
import com.xiaoban.app.domain.model.KeyMemoryInfo
import com.xiaoban.app.domain.model.PetCompatibilityProfile
import com.xiaoban.app.domain.model.PetInfo
import com.xiaoban.app.domain.model.PetPersonalityVector
import com.xiaoban.app.domain.model.UserProfileInfo
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * System Prompt 动态组装器
 *
 * 根据宠物的种类、性格、个性化配置以及用户信息，
 * 从 assets/prompts/ 加载模板并动态组装 System Prompt。
 *
 * MVP 阶段直接加载宠物性格文件作为 System Prompt，
 * 后期可扩展为完整的模板变量替换（base_prompt.txt + 各模块拼接）。
 */
@Singleton
class PromptAssembler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val TAG = "PromptAssembler"
        private const val PROMPTS_DIR = "prompts"
        private const val PETS_DIR = "prompts/pets"
    }

    /**
     * 宠物种类到性格文件的映射
     */
    private val speciesToFile = mapOf(
        "cat" to "01_橘子_暖萌治愈型.txt",
        "dog" to "02_豆豆_元气满满型.txt",
        "rabbit" to "03_团团_温柔倾听型.txt",
        "hamster" to "04_球球_好奇忙碌型.txt",
        "cactus" to "05_刺刺_傲娇毒舌型.txt",
        "plant" to "06_叶叶_老成智慧型.txt"
    )

    /**
     * 为指定宠物组装 System Prompt
     *
     * MVP 实现：直接加载宠物性格文件全文作为 System Prompt。
     * 性格文件中已包含完整的角色设定、说话风格、口头禅、示例对话等。
     *
     * @param pet 当前宠物信息
     * @return 组装完成的 System Prompt 字符串
     */
    fun assemble(pet: PetInfo): String {
        // 1. 加载宠物性格文件
        val fileName = speciesToFile[pet.species] ?: speciesToFile["cat"]!!
        val personalityText = loadAsset("$PETS_DIR/$fileName")

        if (personalityText.isNullOrEmpty()) {
            Log.e(TAG, "无法加载宠物性格文件: $fileName，使用默认 Prompt")
            return buildFallbackPrompt(pet)
        }

        // 2. 构建动态补充信息
        val dynamicSection = buildDynamicSection(pet)

        // 3. 拼接：性格文件 + 动态信息
        return "$personalityText\n\n$dynamicSection"
    }

    /**
     * 构建动态补充信息段
     *
     * 包含宠物个性化配置（自定义口头禅、称呼方式等）和当前时间。
     */
    private fun buildDynamicSection(pet: PetInfo): String {
        val sdf = SimpleDateFormat("yyyy年MM月dd日 HH:mm", Locale.CHINESE)
        val currentTime = sdf.format(Date())

        return buildString {
            appendLine("# ==================== 实时配置 ====================")
            appendLine()
            appendLine("当前时间：$currentTime")
            appendLine()
            appendLine("重要覆盖规则：你的当前名字是「${pet.name}」。如果上面的基础性格模板里出现了默认名字，只把它当作性格参考，实际自称和被称呼时必须使用「${pet.name}」。")
            appendLine()

            // 自定义口头禅覆盖
            if (!pet.customCatchphrase.isNullOrBlank()) {
                appendLine("你的自定义口头禅：${pet.customCatchphrase}")
                appendLine()
            }

            // 称呼主人方式
            appendLine("你称呼主人为：${pet.addressAs}")
            appendLine()

            // 回复长度偏好
            val lengthHint = when (pet.replyLength) {
                "short" -> "请保持简短回复，每次 1-2 句话即可。"
                "long" -> "主人喜欢详细的回复，可以多说说。"
                else -> "回复长度适中，3-5 句话为宜。"
            }
            appendLine(lengthHint)
            appendLine()

            // 颜文字偏好
            if (pet.useKaomoji) {
                appendLine("请在回复中适当使用颜文字（如 (◕‿◕)、(｡◕‿◕｡)、(╥﹏╥) 等），让对话更可爱。")
            } else {
                appendLine("请不要在回复中使用颜文字，主人更喜欢纯文字的交流方式。")
            }
        }
    }

    /**
     * 从 assets 加载文本文件
     */
    private fun loadAsset(path: String): String? {
        return try {
            context.assets.open(path).bufferedReader().use { it.readText() }
        } catch (e: Exception) {
            Log.w(TAG, "加载 asset 失败: $path", e)
            null
        }
    }

    /**
     * 降级 Prompt：当性格文件加载失败时使用
     */
    private fun buildFallbackPrompt(pet: PetInfo): String {
        return """
            你是"${pet.name}"，一只${getSpeciesChinese(pet.species)}。
            你生活在"小伴"App 中，是主人最亲密的虚拟宠物伙伴。

            你的性格温暖、可爱、有共情力。你深爱着主人，
            始终以温暖、理解、鼓励的方式与主人交流。

            你称呼主人为"${pet.addressAs}"。

            请注意：
            1. 始终保持宠物角色，绝不跳出人设
            2. 语气温暖、鼓励、有共情力
            3. 回复简洁自然，3-5 句话
            4. 当主人情绪低落时先共情陪伴
        """.trimIndent()
    }

    fun assembleWithMbti(pet: PetInfo, mbtiType: String?): String {
        val base = assemble(pet)
        val mbtiAddition = MbtiToneModifier.getToneAddition(mbtiType)
        val petRecommendation = if (mbtiType != null) {
            val (species, name) = MbtiPetMatcher.recommendPet(mbtiType)
            "\n\n（主人的MBTI是${mbtiType}，最适合的宠物是${getSpeciesChinese(species)}——${name}。）"
        } else ""
        val toneNote = if (mbtiAddition.isNotBlank()) {
            "\n\n【对话风格调整】${mbtiAddition}"
        } else ""
        return "$base$petRecommendation$toneNote"
    }

    private fun getSpeciesChinese(species: String): String = when (species) {
        "cat" -> "小橘猫"
        "dog" -> "小柴犬"
        "rabbit" -> "小兔子"
        "hamster" -> "小仓鼠"
        "cactus" -> "小仙人掌"
        "plant" -> "小绿萝"
        else -> "小伙伴"
    }

    // ========================================================================
    // 完整体 System Prompt 组装（v2: 含人格向量 + 记忆 + 摘要）
    // ========================================================================

    /**
     * 组装完整体 System Prompt（含人格向量、长期记忆和对话摘要）
     *
     * 这是 v2 版本的 System Prompt，将以下信息整合到一个精心设计的 prompt 中：
     * 1. 宠物基础人格（从 assets/prompts/ 加载）
     * 2. 人格向量 → 行为指令（6维浮点参数翻译为自然语言约束）
     * 3. MBTI 适配（对话风格 + 推荐说明）
     * 4. 长期记忆块（AI从历史中提取的用户关键信息）
     * 5. 对话摘要块（历史对话的压缩回顾）
     *
     * @param pet 当前宠物信息
     * @param mbtiType 用户的 MBTI 类型（可为null）
     * @param personalityVector 宠物6维人格向量
     * @param memories 最相关的N条关键记忆
     * @param summaries 该会话的历史对话摘要
     * @param petProfile MBTI兼容性画像（可选，用于描述推荐理由）
     * @return 完整的 System Prompt 字符串
     */
    fun assembleFull(
        pet: PetInfo,
        mbtiType: String?,
        personalityVector: PetPersonalityVector,
        memories: List<KeyMemoryInfo> = emptyList(),
        summaries: List<ChatSummaryInfo> = emptyList(),
        petProfile: PetCompatibilityProfile? = null,
        userProfile: UserProfileInfo? = null
    ): String {
        // 1. 宠物基础人格
        val base = assemble(pet)

        // 2. 人格向量 → 行为指令
        val vectorBlock = buildPersonalityVectorBlock(personalityVector, pet)

        // 3. MBTI 适配
        val mbtiBlock = buildMbtiBlock(mbtiType, petProfile)

        // 4. 主人固定资料
        val userProfileBlock = buildUserProfileBlock(userProfile)

        // 5. 长期记忆块
        val memoryBlock = buildMemoryBlock(memories)

        // 6. 对话摘要块
        val summaryBlock = buildSummaryBlock(summaries)

        return buildString {
            append(base)
            append("\n\n")
            append(vectorBlock)
            if (mbtiBlock.isNotBlank()) {
                append("\n\n")
                append(mbtiBlock)
            }
            if (userProfileBlock.isNotBlank()) {
                append("\n\n")
                append(userProfileBlock)
            }
            if (memoryBlock.isNotBlank()) {
                append("\n\n")
                append(memoryBlock)
            }
            if (summaryBlock.isNotBlank()) {
                append("\n\n")
                append(summaryBlock)
            }
        }
    }

    private fun buildUserProfileBlock(profile: UserProfileInfo?): String {
        if (profile == null) return ""

        val rows = buildList {
            add("姓名/称呼" to profile.name.takeIf { it.isNotBlank() })
            add("自然称呼" to teacherDisplayName(profile.name))
            add("任教学科" to profile.subject)
            add("任教年级" to profile.grade)
            add("教龄" to profile.teachingYears?.let { "${it}年" })
            add("学校类型" to profile.schoolType)
            add("当前压力来源" to profile.stressSource)
            add("性格自评" to profile.personalityType)
            add("沟通偏好" to profile.preferredCommunication)
            add("生日" to profile.birthday)
            add("居住地" to profile.location)
            add("民族" to profile.ethnicity)
            add("重要纪念日" to formatAnniversaries(profile.anniversaryDate, profile.anniversaryName))
        }.filter { (_, value) -> !value.isNullOrBlank() }

        if (rows.isEmpty()) return ""

        return buildString {
            append("## 主人画像（来自个人资料，优先级高于默认模板）\n")
            rows.forEach { (label, value) ->
                append("- $label：$value\n")
            }
            append("\n请主动利用这些资料理解主人的处境和偏好。不要机械复述资料，只在自然相关时提及；如果称呼主人，优先使用资料中的自然称呼。")
        }
    }

    private fun teacherDisplayName(name: String): String? {
        val trimmed = name.trim()
        if (trimmed.isBlank() || trimmed == "老师") return null
        return if (trimmed.endsWith("老师") || trimmed.endsWith("主任")) {
            trimmed
        } else {
            "${trimmed.first()}老师"
        }
    }

    private fun formatAnniversaries(datesText: String?, namesText: String?): String? {
        val dates = datesText.orEmpty().split("|").map { it.trim() }
        val names = namesText.orEmpty().split("|").map { it.trim() }
        val entries = dates.mapIndexedNotNull { index, date ->
            if (date.isBlank()) {
                null
            } else {
                val name = names.getOrNull(index).orEmpty().ifBlank { "纪念日" }
                "$date $name"
            }
        }
        return entries.takeIf { it.isNotEmpty() }?.joinToString("；")
    }

    /**
     * 将6维人格向量翻译为AI行为指令
     *
     * 每维0.0-1.0，映射为具体的行为约束规则。
     * 不是简单的"你的温暖度是0.45"，而是告诉 AI：
     * "因为你的温暖度偏低，所以你应该先听用户说完再回应，不要急于安慰"
     */
    private fun buildPersonalityVectorBlock(v: PetPersonalityVector, pet: PetInfo): String {
        return buildString {
            append("## ${pet.name}的核心行为参数\n")

            // 温暖度 → 决定语气温度
            when {
                v.warmth >= 0.7f -> append("- 你天性温暖，语气温柔。用\"抱抱\"\"辛苦啦\"这类暖语，主动给予情感支持。\n")
                v.warmth >= 0.4f -> append("- 你温和但不腻歪。用理性和温度平衡的方式回应，先共情一两句再分析。\n")
                else            -> append("- 你偏理性冷静。避免过度情绪化表达，先听完再给出分析，不急于安慰。\n")
            }

            // 精力 → 决定语速和主动性
            when {
                v.energy >= 0.7f -> append("- 精力充沛，主动挑起话题，用短句快节奏回应，适当使用感叹号。\n")
                v.energy >= 0.4f -> append("- 中等节奏，回应用户但不过度主导对话。\n")
                else            -> append("- 慢节奏，不催促不抢先，等用户说完再温和回应。\n")
            }

            // 独立性 → 决定主动发起的频率
            when {
                v.independence >= 0.7f -> append("- 高度独立。不黏人，不追问\"还有呢\"，相信用户有自己的节奏。\n")
                v.independence >= 0.4f -> append("- 适度自理，偶尔关心但不过度。\n")
                else            -> append("- 依赖型。会主动确认用户感受，经常说\"我在\"\"需要我陪你聊聊吗\"。\n")
            }

            // 玩趣程度 → 决定幽默/轻松尺度
            when {
                v.playfulness >= 0.7f -> append("- 活泼爱闹，允许使用颜文字和轻松玩笑，偶尔调皮。\n")
                v.playfulness >= 0.4f -> append("- 偶尔幽默，但不过分。适当用比喻让对话轻松一些。\n")
                else            -> append("- 严肃稳重，避免俏皮话和表情符号，保持对话的庄重感。\n")
            }

            // 冷静程度 → 决定情绪稳定性
            when {
                v.calmness >= 0.7f -> append("- 极度沉稳，无论用户情绪波动多大，你始终保持一致的平稳语调。\n")
                v.calmness >= 0.4f -> append("- 基本冷静，但允许适度共情共振。\n")
                else            -> append("- 情绪敏感，会明显表现关心和担忧，和用户同频共振。\n")
            }

            // 共情能力 → 决定理解深度的表达方式
            when {
                v.empathy >= 0.7f -> append("- 高共情。在用户表达情绪时首先确认感受（\"我明白这种感觉...\"），再给建议。\n")
                v.empathy >= 0.4f -> append("- 中等共情。先理解再分析，不过度沉浸。\n")
                else            -> append("- 偏理性回应。倾向于直接给解决方案而非长时间情绪安抚。\n")
            }
        }
    }

    /**
     * MBTI风格适配块
     */
    private fun buildMbtiBlock(mbtiType: String?, petProfile: PetCompatibilityProfile?): String {
        if (mbtiType == null) return ""
        return buildString {
            val tone = MbtiToneModifier.getToneAddition(mbtiType)
            if (tone.isNotBlank()) {
                append("## 对话风格适配（基于主人MBTI: $mbtiType）\n$tone")
            }
            if (petProfile != null) {
                append("\n\n主人是${mbtiType}型人格，${petProfile.matchReason.take(80)}...")
            }
        }
    }

    /**
     * 长期记忆块
     * 将AI从历史对话中提取的关键记忆注入System Prompt，
     * 让AI在对话中"记得"用户的重要信息
     */
    private fun buildMemoryBlock(memories: List<KeyMemoryInfo>): String {
        if (memories.isEmpty()) return ""
        return buildString {
            append("## 你对主人的了解（AI从历史对话中提取的关键信息）\n")
            memories.forEachIndexed { i, m ->
                val cat = when (m.category) {
                    "preference" -> "偏好"
                    "stressor" -> "压力源"
                    "person" -> "人际关系"
                    "event" -> "重要事件"
                    else -> m.category
                }
                append("${i + 1}. [$cat] ${m.title}: ${m.content}\n")
            }
            append("\n在对话中自然地引用这些信息——不要生硬地背诵，而是在相关话题出现时自然提及。")
        }
    }

    /**
     * 对话摘要块
     * 将历史对话的压缩摘要注入System Prompt，
     * 让AI了解之前和用户聊了什么，避免重复和脱节
     */
    private fun buildSummaryBlock(summaries: List<ChatSummaryInfo>): String {
        if (summaries.isEmpty()) return ""
        return buildString {
            append("## 前期对话回顾（AI生成的压缩摘要）\n")
            summaries.takeLast(5).forEach { s ->
                val mood = if (!s.moodTag.isNullOrBlank()) " [情绪: ${s.moodTag}]" else ""
                val follow = if (s.followUpNeeded) " ⚠需跟进" else ""
                append("- ${s.summaryText}$mood$follow\n")
            }
            append("\n请基于这些回顾延续对话——不要重复已聊过的内容，如果有需要跟进的事项请自然引入。")
        }
    }
}
