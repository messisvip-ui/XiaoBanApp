package com.xiaoban.app.data.prompt

import android.content.Context
import android.util.Log
import com.xiaoban.app.domain.model.PetInfo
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

    private fun getSpeciesChinese(species: String): String = when (species) {
        "cat" -> "小橘猫"
        "dog" -> "小柴犬"
        "rabbit" -> "小兔子"
        "hamster" -> "小仓鼠"
        "cactus" -> "小仙人掌"
        "plant" -> "小绿萝"
        else -> "小伙伴"
    }
}
