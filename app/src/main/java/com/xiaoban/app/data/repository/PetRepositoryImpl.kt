package com.xiaoban.app.data.repository

import com.xiaoban.app.data.local.dao.CareRecordDao
import com.xiaoban.app.data.local.dao.PetAccessoryDao
import com.xiaoban.app.data.local.dao.PetDao
import com.xiaoban.app.data.local.dao.UserProfileDao
import com.xiaoban.app.data.local.entity.CareRecordEntity
import com.xiaoban.app.data.local.entity.PetAccessoryEntity
import com.xiaoban.app.data.local.entity.PetEntity
import com.xiaoban.app.data.local.entity.UserProfileEntity
import com.xiaoban.app.domain.model.PetAccessoryInfo
import com.xiaoban.app.domain.model.PetInfo
import com.xiaoban.app.domain.repository.IPetRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 宠物仓库实现（Data 层）
 *
 * 协调 [PetDao] 和 [CareRecordDao] 完成宠物的领养、喂养（打卡）、
 * 状态更新、个性化配置、升级检查等完整业务逻辑。
 *
 * 包含 Entity <-> Domain Model 的转换扩展函数。
 */
@Singleton
class PetRepositoryImpl @Inject constructor(
    private val petDao: PetDao,
    private val careRecordDao: CareRecordDao,
    private val userProfileDao: UserProfileDao,
    private val petAccessoryDao: PetAccessoryDao
) : IPetRepository {

    // ========================================================================
    // 常量定义
    // ========================================================================

    companion object {
        /** 基础经验值（每次关怀行为至少获得的经验） */
        private const val BASE_EXP = 10

        /** 基础亲密度（每次关怀行为至少获得的亲密度） */
        private const val BASE_AFFINITY = 5

        /** 升级后 maxExperience 的增长系数（每次增加 15%） */
        private const val LEVEL_UP_EXP_GROWTH_RATE = 1.15

        /** 宠物最高等级 */
        private const val MAX_LEVEL = 30

        /** 各关怀类型的经验加成映射 */
        private val TYPE_EXP_BONUS = mapOf(
            "water" to 5,       // 浇水：中等加成
            "walk" to 8,        // 散步：较高加成
            "eye_rest" to 3,    // 护眼休息：低加成
            "smile" to 2,       // 微笑：最低加成
            "exercise" to 10,   // 运动：最高加成
            "breathe" to 6,     // 呼吸练习：中等加成
            "sleep" to 4,       // 睡眠记录：低加成
            "chat" to 7         // 聊天互动：较高加成
        )

        /** 各关怀类型的亲密度加成映射 */
        private val TYPE_AFFINITY_BONUS = mapOf(
            "water" to 3,
            "walk" to 5,
            "eye_rest" to 2,
            "smile" to 4,
            "exercise" to 6,
            "breathe" to 3,
            "sleep" to 2,
            "chat" to 8          // 聊天获得最高亲密度
        )

        /** MVP 默认装扮清单，对应 imagegen 生成的 3D 图标资源。 */
        private val DEFAULT_ACCESSORIES = listOf(
            PetAccessoryEntity(
                accessoryId = "starry_beret",
                petSpecies = "*",
                name = "星星贝雷帽",
                type = "hat",
                iconRes = "accessory_starry_beret",
                requiredLevel = 1,
                requiredAffinity = 0,
                rarity = "common",
                isUnlocked = true
            ),
            PetAccessoryEntity(
                accessoryId = "teacher_scarf",
                petSpecies = "*",
                name = "教师格纹围巾",
                type = "scarf",
                iconRes = "accessory_teacher_scarf",
                requiredLevel = 3,
                requiredAffinity = 20,
                rarity = "common"
            ),
            PetAccessoryEntity(
                accessoryId = "sunflower_pin",
                petSpecies = "*",
                name = "向日葵友情章",
                type = "special",
                iconRes = "accessory_sunflower_pin",
                requiredLevel = 6,
                requiredAffinity = 40,
                rarity = "rare"
            ),
            PetAccessoryEntity(
                accessoryId = "cloud_glasses",
                petSpecies = "*",
                name = "云朵圆眼镜",
                type = "glasses",
                iconRes = "accessory_cloud_glasses",
                requiredLevel = 8,
                requiredAffinity = 50,
                rarity = "rare"
            ),
            PetAccessoryEntity(
                accessoryId = "moon_badge",
                petSpecies = "*",
                name = "月亮安睡徽章",
                type = "special",
                iconRes = "accessory_moon_badge",
                requiredLevel = 12,
                requiredAffinity = 80,
                rarity = "rare"
            ),
            PetAccessoryEntity(
                accessoryId = "leaf_blanket",
                petSpecies = "*",
                name = "小叶毯披肩",
                type = "scarf",
                iconRes = "accessory_leaf_blanket",
                requiredLevel = 16,
                requiredAffinity = 120,
                rarity = "epic"
            ),
            PetAccessoryEntity(
                accessoryId = "bubble_backpack",
                petSpecies = "*",
                name = "泡泡随身包",
                type = "special",
                iconRes = "accessory_bubble_backpack",
                requiredLevel = 20,
                requiredAffinity = 160,
                rarity = "epic"
            ),
            PetAccessoryEntity(
                accessoryId = "cozy_lamp",
                petSpecies = "*",
                name = "暖光小台灯",
                type = "background",
                iconRes = "accessory_cozy_lamp",
                requiredLevel = 26,
                requiredAffinity = 220,
                rarity = "legendary"
            )
        )

        /** 连续打卡天数对应的额外经验加成（阶梯式） */
        private fun streakBonus(streakDays: Int): Int = when {
            streakDays >= 30 -> 15   // 30 天以上：+15
            streakDays >= 14 -> 10   // 14 天以上：+10
            streakDays >= 7 -> 5     // 7 天以上：+5
            streakDays >= 3 -> 3     // 3 天以上：+3
            else -> 0                // 不足 3 天：无额外加成
        }
    }

    // ========================================================================
    // 当前用户 ID（实际项目中应从 UserManager / Session 获取）
    // ========================================================================

    /**
     * 获取当前登录用户 ID
     *
     * TODO: 接入真实的用户管理模块，此处暂用固定占位值
     */
    private fun currentUserId(): String = "default_user"

    /**
     * 确保默认用户存在于数据库中
     *
     * PetEntity 的 user_id 有外键约束指向 UserProfileEntity，
     * 因此在插入宠物前必须确保用户记录存在。
     * MVP 阶段使用 "default_user" 作为固定用户 ID。
     */
    private suspend fun ensureDefaultUserExists() {
        val userId = currentUserId()
        val existingUser = userProfileDao.getUserProfileById(userId)
        if (existingUser == null) {
            val now = System.currentTimeMillis()
            userProfileDao.insertOrUpdate(
                UserProfileEntity(
                    userId = userId,
                    name = "老师",
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
    }

    // ========================================================================
    // IPetRepository 接口实现
    // ========================================================================

    /**
     * 获取当前用户的宠物信息（响应式）
     *
     * 将 [PetEntity] 通过 [toDomain] 转换为 [PetInfo]，
     * 数据库变更时自动发射新值。
     */
    override fun getPet(): Flow<PetInfo?> {
        return petDao.getPetByUserId(currentUserId()).map { it?.toDomain() }
    }

    /**
     * 领养新宠物
     *
     * 创建 PetEntity 并插入数据库，同时初始化宠物的各项默认属性。
     *
     * @param species 宠物种类
     * @param name 宠物名字
     * @param personality 性格类型
     * @return 创建成功的宠物信息
     */
    override suspend fun adoptPet(species: String, name: String, personality: String): PetInfo {
        // 确保默认用户存在（解决外键约束问题）
        ensureDefaultUserExists()

        // 检查是否已经领养过宠物（每用户仅允许一只）
        val existingPet = petDao.getPetByUserId(currentUserId()).first()
        if (existingPet != null) {
            throw IllegalStateException("你已经领养了宠物「${existingPet.name}」，请先放弃领养再领养新宠物")
        }

        val now = System.currentTimeMillis()
        val petId = UUID.randomUUID().toString()

        val entity = PetEntity(
            petId = petId,
            userId = currentUserId(),
            name = name,
            species = species,
            personality = personality,
            customPersonality = null,
            customCatchphrase = null,
            addressAs = "主人",
            replyLength = "medium",
            useKaomoji = true,
            level = 1,
            experience = 0,
            maxExperience = 100,
            affinity = 0,
            mood = "happy",
            hunger = 50,
            energy = 80,
            equippedAccessoryId = null,
            birthday = now,
            lastFedAt = now,
            lastInteractionAt = now,
            createdAt = now,
            updatedAt = now
        )

        petDao.insertPet(entity)
        return entity.toDomain()
    }

    /**
     * 喂养宠物（打卡行为）
     *
     * 完整流程：
     * 1. 获取当前宠物信息（不存在则抛异常）
     * 2. 查询连续打卡天数，计算经验加成
     * 3. 计算总经验值和亲密度增量
     * 4. 更新宠物的经验和亲密度
     * 5. 记录关怀行为到 care_record 表
     * 6. 更新最后喂食时间
     * 7. 检查是否触发升级
     * 8. 返回最新的宠物信息
     *
     * @param type 关怀类型
     * @return 更新后的宠物信息
     * @throws IllegalStateException 如果尚未领养宠物
     */
    override suspend fun feedPet(type: String): PetInfo {
        // 使用 first() 获取 Flow 的首个发射值（一次性查询）
        val pet = petDao.getPetByUserId(currentUserId()).first()?.toDomain()
            ?: throw IllegalStateException("尚未领养宠物，无法进行喂养操作")

        // 计算连续打卡天数
        val streakDays = calculateStreak(currentUserId(), type)

        // 计算经验值增量：基础 + 类型加成 + 连续打卡奖励
        val typeBonus = TYPE_EXP_BONUS[type] ?: 0
        val streakExpBonus = streakBonus(streakDays)
        val totalExp = BASE_EXP + typeBonus + streakExpBonus

        // 计算亲密度增量：基础 + 类型加成
        val affinityBonus = TYPE_AFFINITY_BONUS[type] ?: 0
        val totalAffinity = BASE_AFFINITY + affinityBonus

        val now = System.currentTimeMillis()

        // 更新宠物经验值和亲密度
        petDao.addExpAndAffinity(
            petId = pet.petId,
            expDelta = totalExp,
            affinityDelta = totalAffinity,
            interactionAt = now,
            updatedAt = now
        )

        // 记录关怀行为
        val record = CareRecordEntity(
            recordId = UUID.randomUUID().toString(),
            petId = pet.petId,
            userId = currentUserId(),
            type = type,
            completedAt = now,
            expGained = totalExp,
            affinityGained = totalAffinity,
            note = null
        )
        careRecordDao.insertRecord(record)

        // 更新最后喂食时间，同时降低饥渴度（每次喂食恢复 15 点饥渴）
        val newHunger = (pet.hunger - 15).coerceIn(0, 100)
        petDao.updateLastFed(
            petId = pet.petId,
            fedAt = now,
            hunger = newHunger,
            updatedAt = now
        )

        // 检查是否触发升级
        checkLevelUp()

        // 返回最新的宠物信息（一次性查询）
        return petDao.getPetByIdOnce(pet.petId)?.toDomain()
            ?: throw IllegalStateException("宠物数据异常：更新后无法查询到宠物信息")
    }

    /**
     * 更新宠物实时状态（心情、饥渴度、精力值）
     *
     * @throws IllegalStateException 如果尚未领养宠物
     */
    override suspend fun updatePetStatus(mood: String, hunger: Int, energy: Int) {
        val pet = petDao.getPetByUserId(currentUserId()).first()?.toDomain()
            ?: throw IllegalStateException("尚未领养宠物，无法更新状态")

        petDao.updatePetStatus(
            petId = pet.petId,
            mood = mood,
            hunger = hunger.coerceIn(0, 100),
            energy = energy.coerceIn(0, 100)
        )
    }

    /**
     * 更新宠物个性化配置
     *
     * 获取当前宠物数据，仅更新传入的非 null 字段，其余保持不变。
     *
     * @throws IllegalStateException 如果尚未领养宠物
     */
    override suspend fun updatePetConfig(
        name: String?,
        personality: String?,
        customPersonality: String?,
        catchphrase: String?,
        addressAs: String?,
        replyLength: String?,
        useKaomoji: Boolean?
    ) {
        val pet = petDao.getPetByUserId(currentUserId()).first()?.toDomain()
            ?: throw IllegalStateException("尚未领养宠物，无法更新配置")

        // 获取完整的 Entity 用于部分更新
        val entity = petDao.getPetByIdOnce(pet.petId)
            ?: throw IllegalStateException("宠物数据异常")

        val now = System.currentTimeMillis()
        val updatedEntity = entity.copy(
            name = name ?: entity.name,
            personality = personality ?: entity.personality,
            customPersonality = customPersonality ?: entity.customPersonality,
            customCatchphrase = catchphrase ?: entity.customCatchphrase,
            addressAs = addressAs ?: entity.addressAs,
            replyLength = replyLength ?: entity.replyLength,
            useKaomoji = useKaomoji ?: entity.useKaomoji,
            updatedAt = now
        )
        petDao.updatePet(updatedEntity)
    }

    /**
     * 检查并执行升级
     *
     * 升级规则：
     * - 当前经验值 >= 升级所需经验值时触发
     * - 等级 + 1，经验值减去 maxExperience（溢出部分保留）
     * - maxExperience 增加 20%（向上取整）
     * - 最高等级 30，满级后经验值不再累计
     *
     * @return 如果触发了升级，返回更新后的宠物信息；否则返回 null
     */
    override suspend fun checkLevelUp(): PetInfo? {
        // 使用 first() 获取 Flow 的首个发射值
        val petId = petDao.getPetByUserId(currentUserId()).first()?.petId
            ?: return null

        var entity = petDao.getPetByIdOnce(petId) ?: return null

        // 已达到最高等级，不再升级
        if (entity.level >= MAX_LEVEL) return null

        // 经验值未达到升级条件
        if (entity.experience < entity.maxExperience) return null

        // 使用 while 循环处理一次获得足够经验跨越多级的情况
        var didLevelUp = false
        while (entity.experience >= entity.maxExperience && entity.level < MAX_LEVEL) {
            val newLevel = entity.level + 1
            val remainingExp = entity.experience - entity.maxExperience
            val newMaxExp = (entity.maxExperience * LEVEL_UP_EXP_GROWTH_RATE).toInt()

            petDao.updatePetLevel(
                petId = entity.petId,
                level = newLevel,
                experience = remainingExp,
                maxExperience = newMaxExp,
                affinity = entity.affinity,
                updatedAt = System.currentTimeMillis()
            )

            // 重新读取更新后的实体，用于下一次循环判断
            entity = petDao.getPetByIdOnce(entity.petId) ?: return null
            didLevelUp = true
        }

        return if (didLevelUp) entity.toDomain() else null
    }

    /**
     * 放弃领养
     *
     * 删除当前宠物数据，关联的关怀记录通过外键 CASCADE 自动删除。
     *
     * @throws IllegalStateException 如果尚未领养宠物
     */
    override suspend fun abandonPet() {
        val entity = petDao.getPetByUserId(currentUserId()).first()
            ?: throw IllegalStateException("尚未领养宠物，无法执行放弃操作")

        petDao.deletePet(entity.petId)
    }

    override fun getAccessoriesForCurrentPet(): Flow<List<PetAccessoryInfo>> = flow {
        ensureDefaultAccessoriesSeeded()
        emitAll(
            combine(
                petDao.getPetByUserId(currentUserId()),
                petAccessoryDao.observeAllAccessories()
            ) { pet, accessories ->
                if (pet == null) {
                    emptyList()
                } else {
                    accessories
                        .filter { it.petSpecies == "*" || it.petSpecies == pet.species }
                        .sortedWith(
                            compareBy<PetAccessoryEntity> { it.requiredLevel }
                                .thenBy { it.requiredAffinity }
                        )
                        .map { it.toDomain(pet) }
                }
            }
        )
    }

    override suspend fun getAccessoryById(accessoryId: String): PetAccessoryInfo? {
        ensureDefaultAccessoriesSeeded()
        val pet = petDao.getPetByUserId(currentUserId()).first() ?: return null
        val accessory = petAccessoryDao.getAccessoryById(accessoryId) ?: return null
        if (accessory.petSpecies != "*" && accessory.petSpecies != pet.species) {
            return null
        }
        return accessory.toDomain(pet)
    }

    override suspend fun equipAccessory(accessoryId: String?) {
        val pet = petDao.getPetByUserId(currentUserId()).first()
            ?: throw IllegalStateException("尚未领养宠物，无法装备装扮")

        if (accessoryId == null) {
            petAccessoryDao.getEquippedAccessories(pet.species).forEach { accessory ->
                petAccessoryDao.equipAccessory(accessory.accessoryId, false)
            }
            petDao.updateEquippedAccessory(pet.petId, null)
            return
        }

        ensureDefaultAccessoriesSeeded()
        val accessory = petAccessoryDao.getAccessoryById(accessoryId)
            ?: throw IllegalArgumentException("装扮不存在")

        if (accessory.petSpecies != "*" && accessory.petSpecies != pet.species) {
            throw IllegalStateException("这件装扮不适合当前小伙伴")
        }

        val domain = accessory.toDomain(pet)
        if (!domain.isUnlocked) {
            throw IllegalStateException("还没有达到这件装扮的解锁条件")
        }

        petAccessoryDao.getEquippedAccessories(pet.species).forEach { equipped ->
            petAccessoryDao.equipAccessory(equipped.accessoryId, false)
        }
        petAccessoryDao.equipAccessory(accessory.accessoryId, true)
        petDao.updateEquippedAccessory(pet.petId, accessory.accessoryId)
    }

    // ========================================================================
    // 连续打卡天数计算（替代 Room 不支持的递归 CTE）
    // ========================================================================

    private suspend fun ensureDefaultAccessoriesSeeded() {
        if (petAccessoryDao.getAllAccessories().isEmpty()) {
            petAccessoryDao.insertAccessories(DEFAULT_ACCESSORIES)
        }
    }

    /**
     * 计算某类型关怀行为的连续打卡天数
     *
     * 从 DAO 获取最近30天去重日期列表（降序），然后从"今天"开始
     * 向前逐天检查是否有记录，直到出现断档为止。
     */
    private suspend fun calculateStreak(userId: String, type: String): Int {
        val thirtyDaysAgo = System.currentTimeMillis() - 30L * 86_400_000L
        val dates = careRecordDao.getRecentDistinctDates(userId, type, thirtyDaysAgo)
        if (dates.isEmpty()) return 0

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        val today = sdf.format(cal.time)

        // 如果今天没有记录，从昨天开始算
        if (dates.first() != today) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }

        var streak = 0
        for (dateStr in dates) {
            val expected = sdf.format(cal.time)
            if (dateStr == expected) {
                streak++
                cal.add(Calendar.DAY_OF_YEAR, -1)
            } else if (dateStr < expected) {
                // 日期跳跃，说明有断档
                break
            }
        }
        return streak
    }

    // ========================================================================
    // Entity <-> Domain Model 转换扩展函数
    // ========================================================================

    /**
     * 将 [PetEntity]（数据库实体）转换为 [PetInfo]（Domain 模型）
     */
    private fun PetEntity.toDomain(): PetInfo = PetInfo(
        petId = petId,
        userId = userId,
        name = name,
        species = species,
        personality = personality,
        customPersonality = customPersonality,
        customCatchphrase = customCatchphrase,
        addressAs = addressAs,
        replyLength = replyLength,
        useKaomoji = useKaomoji,
        level = level,
        experience = experience,
        maxExperience = maxExperience,
        affinity = affinity,
        mood = mood,
        hunger = hunger,
        energy = energy,
        equippedAccessoryId = equippedAccessoryId,
        birthday = birthday,
        lastFedAt = lastFedAt,
        lastInteractionAt = lastInteractionAt,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun PetAccessoryEntity.toDomain(pet: PetEntity): PetAccessoryInfo = PetAccessoryInfo(
        accessoryId = accessoryId,
        petSpecies = petSpecies,
        name = name,
        type = type,
        iconRes = iconRes,
        requiredLevel = requiredLevel,
        requiredAffinity = requiredAffinity,
        rarity = rarity,
        isUnlocked = isUnlocked || (pet.level >= requiredLevel && pet.affinity >= requiredAffinity),
        isEquipped = isEquipped || pet.equippedAccessoryId == accessoryId
    )

    /**
     * 将 [PetInfo]（Domain 模型）转换为 [PetEntity]（数据库实体）
     */
    private fun PetInfo.toEntity(): PetEntity = PetEntity(
        petId = petId,
        userId = userId,
        name = name,
        species = species,
        personality = personality,
        customPersonality = customPersonality,
        customCatchphrase = customCatchphrase,
        addressAs = addressAs,
        replyLength = replyLength,
        useKaomoji = useKaomoji,
        level = level,
        experience = experience,
        maxExperience = maxExperience,
        affinity = affinity,
        mood = mood,
        hunger = hunger,
        energy = energy,
        equippedAccessoryId = equippedAccessoryId,
        birthday = birthday,
        lastFedAt = lastFedAt,
        lastInteractionAt = lastInteractionAt,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
