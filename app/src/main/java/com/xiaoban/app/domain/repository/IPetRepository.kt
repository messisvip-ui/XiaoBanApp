package com.xiaoban.app.domain.repository

import com.xiaoban.app.domain.model.PetAccessoryInfo
import com.xiaoban.app.domain.model.PetInfo
import kotlinx.coroutines.flow.Flow

/**
 * 宠物仓库接口（Domain 层）
 *
 * 定义宠物相关的数据操作契约，包括领养、喂养（打卡）、状态更新、
 * 个性化配置、升级检查和放弃领养等功能。
 *
 * 实现类 [PetRepositoryImpl] 负责协调 PetDao（本地数据库）完成具体操作。
 */
interface IPetRepository {

    /**
     * 获取当前用户的宠物信息（响应式监听）
     *
     * 使用 Flow 实时监听宠物数据变化，当数据库中的宠物信息更新时
     * 会自动发射新值，驱动 UI 刷新。
     *
     * @return 宠物信息的 Flow，如果尚未领养则发射 null
     */
    fun getPet(): Flow<PetInfo?>

    /**
     * 领养新宠物
     *
     * 创建一只新宠物并保存到本地数据库。每用户仅允许一只宠物，
     * 调用前应确保用户尚未领养（或已放弃前一只）。
     *
     * @param species 宠物种类：cat/dog/rabbit/hamster/cactus/plant
     * @param name 宠物名字
     * @param personality 性格类型：warm_cute/tsundere/rational/energetic/wise/custom
     * @return 创建成功的宠物信息
     */
    suspend fun adoptPet(species: String, name: String, personality: String): PetInfo

    /**
     * 喂养宠物（打卡行为）
     *
     * 执行一次关怀行为（如浇水、散步、护眼休息等），
     * 增加宠物经验值和亲密度，并记录关怀记录。
     *
     * 经验值计算规则：
     * - 基础经验：10 点
     * - 类型加成：不同类型有不同的额外加成
     * - 连续打卡奖励：连续天数越多，额外加成越高
     *
     * @param type 关怀类型：water/walk/eye_rest/smile/exercise/breathe/sleep/chat
     * @return 更新后的宠物信息
     */
    suspend fun feedPet(type: String): PetInfo

    /**
     * 更新宠物实时状态
     *
     * 用于定时器或交互后快速刷新宠物的三项实时状态指标。
     *
     * @param mood 当前心情：happy/normal/sleepy/sad
     * @param hunger 饥渴度 0-100
     * @param energy 精力值 0-100
     */
    suspend fun updatePetStatus(mood: String, hunger: Int, energy: Int)

    /**
     * 更新宠物个性化配置
     *
     * 支持部分更新，仅传入需要修改的字段即可（null 值表示不修改）。
     *
     * @param name 宠物名字（null 表示不修改）
     * @param personality 性格类型（null 表示不修改）
     * @param customPersonality 自定义性格描述（null 表示不修改）
     * @param catchphrase 自定义口头禅（null 表示不修改）
     * @param addressAs 称呼主人的方式（null 表示不修改）
     * @param replyLength 回复长度偏好（null 表示不修改）
     * @param useKaomoji 是否使用颜文字（null 表示不修改）
     */
    suspend fun updatePetConfig(
        name: String? = null,
        personality: String? = null,
        customPersonality: String? = null,
        catchphrase: String? = null,
        addressAs: String? = null,
        replyLength: String? = null,
        useKaomoji: Boolean? = null
    )

    /**
     * 检查并执行升级
     *
     * 如果当前经验值已达到升级所需经验值，则执行升级操作：
     * - level + 1
     * - experience 归零（溢出部分保留）
     * - maxExperience 增加 20%
     *
     * @return 如果触发了升级，返回更新后的宠物信息；否则返回 null
     */
    suspend fun checkLevelUp(): PetInfo?

    /**
     * 放弃领养
     *
     * 删除当前宠物及其所有关联数据（关怀记录等，通过外键 CASCADE 自动删除）。
     * 此操作不可撤销，应在 UI 上给予二次确认。
     */
    suspend fun abandonPet()

    /**
     * 获取当前宠物可用的装扮列表。
     */
    fun getAccessoriesForCurrentPet(): Flow<List<PetAccessoryInfo>>

    /**
     * 根据 ID 获取一个装扮。
     */
    suspend fun getAccessoryById(accessoryId: String): PetAccessoryInfo?

    /**
     * 装备指定装扮；传 null 时卸下当前装扮。
     */
    suspend fun equipAccessory(accessoryId: String?)
}
