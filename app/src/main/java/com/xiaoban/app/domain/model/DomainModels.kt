package com.xiaoban.app.domain.model

/**
 * Domain 层数据模型
 *
 * 定义所有在 Domain 层使用的纯 Kotlin 数据类，
 * 不依赖任何 Android 框架或第三方持久化库。
 * Data 层负责 Entity 与 Domain Model 之间的转换。
 */

// ============================================================================
// 宠物相关
// ============================================================================

/**
 * 宠物信息（Domain 模型）
 *
 * 包含宠物的基本属性、状态、等级与个性化配置。
 * 对应 [PetEntity]，但不包含 Room 注解和数据库相关字段。
 *
 * @property petId 宠物唯一标识 (UUID)
 * @property userId 所属用户 ID
 * @property name 宠物名字
 * @property species 宠物种类：cat/dog/rabbit/hamster/cactus/plant
 * @property personality 性格类型：warm_cute/tsundere/rational/energetic/wise/custom
 * @property customPersonality 自定义性格描述（personality 为 custom 时使用）
 * @property customCatchphrase 自定义口头禅
 * @property addressAs 称呼主人的方式：主人/老师/姓名/昵称
 * @property replyLength 回复长度偏好：short/medium/long
 * @property useKaomoji 是否在对话中使用颜文字
 * @property level 宠物等级（1-30）
 * @property experience 当前经验值
 * @property maxExperience 当前等级升级所需经验值
 * @property affinity 亲密度（无上限）
 * @property mood 当前心情：happy/normal/sleepy/sad
 * @property hunger 饥渴度 0-100
 * @property energy 精力值 0-100
 * @property equippedAccessoryId 当前装备的装饰物 ID
 * @property birthday 领养时间戳（毫秒）
 * @property lastFedAt 最后一次喂食时间戳
 * @property lastInteractionAt 最后一次互动时间戳
 * @property createdAt 创建时间戳
 * @property updatedAt 最后更新时间戳
 */
data class PetInfo(
    val petId: String,
    val userId: String,
    val name: String,
    val species: String,
    val personality: String,
    val customPersonality: String? = null,
    val customCatchphrase: String? = null,
    val addressAs: String = "主人",
    val replyLength: String = "medium",
    val useKaomoji: Boolean = true,
    val level: Int = 1,
    val experience: Int = 0,
    val maxExperience: Int = 100,
    val affinity: Int = 0,
    val mood: String = "happy",
    val hunger: Int = 50,
    val energy: Int = 80,
    val equippedAccessoryId: String? = null,
    val birthday: Long,
    val lastFedAt: Long,
    val lastInteractionAt: Long,
    val createdAt: Long,
    val updatedAt: Long
)

/**
 * 宠物装扮信息（Domain 模型）
 *
 * 展示宠物可佩戴或收藏的装饰物，并根据当前宠物等级/亲密度判断是否可用。
 */
data class PetAccessoryInfo(
    val accessoryId: String,
    val petSpecies: String,
    val name: String,
    val type: String,
    val iconRes: String,
    val requiredLevel: Int,
    val requiredAffinity: Int,
    val rarity: String,
    val isUnlocked: Boolean,
    val isEquipped: Boolean
)

// ============================================================================
// 对话相关
// ============================================================================

/**
 * 对话消息信息（Domain 模型）
 *
 * 表示用户与宠物 AI 之间的一条对话消息。
 * 支持离线草稿标记和收藏功能。
 *
 * @property messageId 消息唯一标识 (UUID)
 * @property conversationId 对话分组 ID（同一轮对话共享同一 ID）
 * @property role 消息角色：user/assistant/system
 * @property content 消息文本内容
 * @property timestamp 消息时间戳（毫秒）
 * @property tokenCount Token 数量（用于上下文窗口管理）
 * @property isOfflineDraft 是否为离线草稿
 * @property offlineWriteTime 离线时写入的时间戳
 * @property isFavorite 是否已收藏
 * @property summaryId 关联的对话摘要 ID
 */
data class ChatMessageInfo(
    val messageId: String,
    val conversationId: String,
    val role: String,
    val content: String,
    val timestamp: Long,
    val tokenCount: Int? = null,
    val isOfflineDraft: Boolean = false,
    val offlineWriteTime: Long? = null,
    val isFavorite: Boolean = false,
    val summaryId: String? = null,
    val isError: Boolean = false
)

/**
 * 流式对话结果（Domain 模型）
 *
 * 用于表示 AI 流式回复过程中的每一个数据块。
 * 当 [isComplete] 为 true 时，[fullContent] 包含完整的 AI 回复文本。
 *
 * @property chunk 当前增量文本块（流式推送的一小段文字），完成时为 null
 * @property isComplete 流式传输是否已完成
 * @property fullContent 完整回复内容（仅在 isComplete = true 时有值）
 */
data class ChatResult(
    val chunk: String? = null,
    val isComplete: Boolean = false,
    val fullContent: String? = null
)

// ============================================================================
// 记忆相关
// ============================================================================

/**
 * 关键记忆信息（Domain 模型 - 长期记忆）
 *
 * 由 AI 从对话中提取的用户重要信息，如偏好、重要人物、压力来源等。
 * 在后续对话中被检索引用，实现跨会话的个性化陪伴。
 *
 * @property memoryId 记忆唯一标识 (UUID)
 * @property userId 所属用户 ID
 * @property category 记忆类别：person/event/preference/stressor
 * @property title 记忆标题（如"小明-班上问题学生"）
 * @property content 记忆详细内容
 * @property importance 重要度评分 0.0-1.0，影响检索优先级
 * @property createdAt 记忆创建时间戳（毫秒）
 * @property lastAccessedAt 最后被 AI 引用/访问的时间戳
 * @property sourceMessageId 来源消息 ID
 */
data class KeyMemoryInfo(
    val memoryId: String,
    val userId: String,
    val category: String,
    val title: String,
    val content: String,
    val importance: Float,
    val createdAt: Long,
    val lastAccessedAt: Long = createdAt,
    val sourceMessageId: String? = null
)

/**
 * 对话摘要信息（Domain 模型 - 中期记忆）
 *
 * 由 AI 对历史对话进行压缩摘要，用于节省上下文窗口。
 * 包含情绪标签和跟进事项标记。
 *
 * @property summaryId 摘要唯一标识 (UUID)
 * @property conversationId 所属对话分组 ID
 * @property summaryText 摘要文本（50-100 字，概括对话核心内容）
 * @property moodTag 情绪标签（从对话中提取的主要情绪）
 * @property followUpNeeded 是否有需要后续跟进的事项
 * @property messageCount 本摘要包含的原始消息数量
 * @property createdAt 摘要创建时间戳（毫秒）
 */
data class ChatSummaryInfo(
    val summaryId: String,
    val conversationId: String,
    val summaryText: String,
    val moodTag: String? = null,
    val followUpNeeded: Boolean = false,
    val messageCount: Int = 0,
    val createdAt: Long
)

// ============================================================================
// 心情记录相关
// ============================================================================

/**
 * 心情记录（Domain 模型）
 *
 * 每日心情打卡记录，支持 6 种心情状态和触发因素记录。
 * 用于生成心情趋势图表，帮助教师自我觉察情绪变化。
 *
 * @property entryId 记录唯一标识 (UUID)
 * @property userId 所属用户 ID
 * @property date 记录日期，格式 "yyyy-MM-dd"（同一天只允许一条记录）
 * @property moodScore 心情分数 1-6，对应 6 种心情状态
 * @property moodLabel 心情标签：happy/calm/tired/anxious/sad/angry
 * @property triggers 触发因素列表
 * @property note 备注（当日心情文字描述）
 * @property createdAt 记录创建时间戳（毫秒）
 */
data class MoodRecord(
    val entryId: String,
    val userId: String,
    val date: String,
    val moodScore: Int,
    val moodLabel: String,
    val triggers: List<String> = emptyList(),
    val note: String? = null,
    val poemText: String? = null,
    val empathyText: String? = null,
    val createdAt: Long
)

// ============================================================================
// 用户相关
// ============================================================================

/**
 * 教师用户信息（Domain 模型）
 *
 * 存储教师的基本信息、教学背景和心理疗愈偏好设置。
 *
 * @property userId 用户唯一标识 (UUID)
 * @property name 姓名或昵称
 * @property subject 任教学科（语文/数学/英语等）
 * @property grade 任教年级（一年级/高一等）
 * @property teachingYears 教龄（年）
 * @property schoolType 学校类型：公立/私立/特殊
 * @property stressSource 当前最大压力来源
 * @property personalityType 性格自评：内向/外向/中性
 * @property preferredCommunication 喜欢的沟通方式：直接建议/先倾听再建议/纯倾听
 * @property avatarUri 头像本地路径
 * @property createdAt 创建时间戳（毫秒）
 * @property updatedAt 最后更新时间戳（毫秒）
 */
data class UserProfileInfo(
    val userId: String,
    val name: String,
    val subject: String? = null,
    val grade: String? = null,
    val teachingYears: Int? = null,
    val schoolType: String? = null,
    val stressSource: String? = null,
    val personalityType: String? = null,
    val preferredCommunication: String? = null,
    val mbtiType: String? = null,
    val avatarUri: String? = null,
    val birthday: String? = null,
    val location: String? = null,
    val ethnicity: String? = null,
    val anniversaryDate: String? = null,
    val anniversaryName: String? = null,
    val createdAt: Long,
    val updatedAt: Long
)

// ============================================================================
// 成就相关
// ============================================================================

/**
 * 成就信息（Domain 模型）
 *
 * 游戏化成就系统，激励教师持续进行心理疗愈和自我关怀行为。
 *
 * @property achievementId 成就唯一标识
 * @property userId 所属用户 ID
 * @property title 成就标题（如"水润守护者"）
 * @property description 成就描述
 * @property iconRes 图标资源名称（对应 drawable 资源）
 * @property conditionType 条件类型：streak_water/streak_overall/total_water/total_exercise/total_chat/pet_level
 * @property targetValue 解锁所需的目标值
 * @property currentValue 当前进度值
 * @property isUnlocked 是否已解锁
 * @property unlockedAt 解锁时间戳（毫秒，未解锁为 null）
 */
data class AchievementInfo(
    val achievementId: String,
    val userId: String,
    val title: String,
    val description: String,
    val iconRes: String,
    val conditionType: String,
    val targetValue: Int,
    val currentValue: Int = 0,
    val isUnlocked: Boolean = false,
    val unlockedAt: Long? = null
)
