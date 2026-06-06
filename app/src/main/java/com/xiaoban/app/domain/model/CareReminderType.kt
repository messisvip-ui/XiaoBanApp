package com.xiaoban.app.domain.model

/**
 * 用户可选择的关怀提醒类型。
 */
enum class CareReminderType(
    val id: String,
    val label: String,
    val description: String,
    val notificationBody: String
) {
    Water(
        id = "water",
        label = "喝水",
        description = "补一点水分",
        notificationBody = "喝口水吧，嗓子和心情都照顾一下。"
    ),
    Exercise(
        id = "exercise",
        label = "运动",
        description = "站起来活动",
        notificationBody = "站起来活动一下，身体会轻松一点。"
    ),
    EyeRest(
        id = "eye_rest",
        label = "护眼",
        description = "看远处休息",
        notificationBody = "看向远处，让眼睛休息一会儿。"
    ),
    Breathe(
        id = "breathe",
        label = "呼吸",
        description = "慢慢放松",
        notificationBody = "慢慢吸气、呼气，先把自己接住。"
    ),
    Smile(
        id = "smile",
        label = "微笑",
        description = "给自己一点暖意",
        notificationBody = "给自己一个小小的笑，今天也辛苦了。"
    );

    companion object {
        val defaultTypes: List<CareReminderType> = listOf(Water, Exercise, EyeRest, Breathe)

        fun fromId(id: String): CareReminderType? = values().firstOrNull { it.id == id }

        fun parseIds(value: String?): List<CareReminderType> {
            val parsed = value.orEmpty()
                .split(',')
                .mapNotNull { fromId(it.trim()) }
                .distinct()
            return parsed.ifEmpty { defaultTypes }
        }

        fun serialize(types: Collection<CareReminderType>): String {
            return types.distinct().joinToString(",") { it.id }
        }
    }
}
