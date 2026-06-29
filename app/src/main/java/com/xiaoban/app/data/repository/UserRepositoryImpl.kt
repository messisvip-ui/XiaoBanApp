package com.xiaoban.app.data.repository

import com.xiaoban.app.data.local.dao.UserProfileDao
import com.xiaoban.app.data.local.entity.UserProfileEntity
import com.xiaoban.app.domain.model.UserProfileInfo
import com.xiaoban.app.domain.repository.IUserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 用户仓库实现（Data 层）
 *
 * 协调 [UserProfileDao] 完成教师用户档案的获取、保存和部分更新操作。
 *
 * 包含 Entity <-> Domain Model 的转换扩展函数。
 *
 * 设计说明：
 * - 应用中通常只有一个本地用户，因此 getUserProfile() 直接取第一条记录
 * - updateUserProfile() 采用"读取-合并-写入"模式实现部分字段更新
 */
@Singleton
class UserRepositoryImpl @Inject constructor(
    private val userProfileDao: UserProfileDao
) : IUserRepository {

    // ========================================================================
    // 当前用户 ID
    // ========================================================================

    private fun currentUserId(): String = "default_user"

    // ========================================================================
    // IUserRepository 接口实现
    // ========================================================================

    /**
     * 获取当前用户档案（响应式监听）
     *
     * 将 [UserProfileEntity] 通过 [toDomain] 转换为 [UserProfileInfo]，
     * 数据库变更时自动发射新值驱动 UI 刷新。
     */
    override fun getUserProfile(): Flow<UserProfileInfo?> {
        return userProfileDao.getUserProfile().map { it?.toDomain() }
    }

    /**
     * 保存用户档案
     *
     * 将 Domain Model 转换为 Entity 后插入数据库（REPLACE 策略）。
     *
     * @param profile 用户档案信息
     */
    override suspend fun saveUserProfile(profile: UserProfileInfo) {
        val existing = userProfileDao.getUserProfileById(profile.userId)
        val entity = profile.toEntity()
        if (existing == null) {
            userProfileDao.insertOrUpdate(entity)
        } else {
            userProfileDao.updateProfile(entity.copy(createdAt = existing.createdAt))
        }
    }

    /**
     * 部分更新用户档案
     *
     * 实现流程：
     * 1. 从数据库读取当前完整的用户档案
     * 2. 仅替换传入的非 null 字段，保留其余字段不变
     * 3. 更新 updatedAt 时间戳
     * 4. 写回数据库
     *
     * 注意：如果用户档案尚未创建（为 null），则创建一个默认档案，
     * 仅包含传入的非 null 字段值。
     *
     * @throws IllegalStateException 如果无法获取当前用户 ID
     */
    override suspend fun updateUserProfile(
        name: String?,
        subject: String?,
        grade: String?,
        teachingYears: Int?,
        schoolType: String?,
        stressSource: String?,
        personalityType: String?,
        preferredCommunication: String?,
        mbtiType: String?,
        birthday: String?,
        location: String?,
        ethnicity: String?,
        anniversaryDate: String?,
        anniversaryName: String?,
        avatarUri: String?
    ) {
        val userId = currentUserId()
        val now = System.currentTimeMillis()

        // 获取当前档案
        val existing = userProfileDao.getUserProfileById(userId)

        if (existing != null) {
            // 档案已存在：合并更新
            val updated = existing.copy(
                name = name ?: existing.name,
                subject = subject ?: existing.subject,
                grade = grade ?: existing.grade,
                teachingYears = teachingYears ?: existing.teachingYears,
                schoolType = schoolType ?: existing.schoolType,
                stressSource = stressSource ?: existing.stressSource,
                personalityType = personalityType ?: existing.personalityType,
                preferredCommunication = preferredCommunication ?: existing.preferredCommunication,
                mbtiType = mbtiType ?: existing.mbtiType,
                birthday = birthday ?: existing.birthday,
                location = location ?: existing.location,
                ethnicity = ethnicity ?: existing.ethnicity,
                anniversaryDate = anniversaryDate ?: existing.anniversaryDate,
                anniversaryName = anniversaryName ?: existing.anniversaryName,
                avatarUri = avatarUri ?: existing.avatarUri,
                updatedAt = now
            )
            userProfileDao.updateProfile(updated)
        } else {
            // 档案不存在：创建默认档案（仅填充传入的字段）
            val newProfile = UserProfileEntity(
                userId = userId,
                name = name ?: "老师",
                subject = subject,
                grade = grade,
                teachingYears = teachingYears,
                schoolType = schoolType,
                stressSource = stressSource,
                personalityType = personalityType,
                preferredCommunication = preferredCommunication,
                mbtiType = mbtiType,
                birthday = birthday,
                location = location,
                ethnicity = ethnicity,
                anniversaryDate = anniversaryDate,
                anniversaryName = anniversaryName,
                avatarUri = avatarUri,
                createdAt = now,
                updatedAt = now
            )
            userProfileDao.insertOrUpdate(newProfile)
        }
    }

    override suspend fun updateMbtiType(mbtiType: String?) {
        val userId = currentUserId()
        val now = System.currentTimeMillis()
        if (userProfileDao.getUserProfileById(userId) == null) {
            userProfileDao.insertOrUpdate(
                UserProfileEntity(
                    userId = userId,
                    name = "老师",
                    mbtiType = mbtiType,
                    createdAt = now,
                    updatedAt = now
                )
            )
        } else {
            userProfileDao.updateMbtiType(userId, mbtiType, now)
        }
    }

    // ========================================================================
    // Entity <-> Domain Model 转换扩展函数
    // ========================================================================

    /**
     * 将 [UserProfileEntity]（数据库实体）转换为 [UserProfileInfo]（Domain 模型）
     */
    private fun UserProfileEntity.toDomain(): UserProfileInfo = UserProfileInfo(
        userId = userId,
        name = name,
        subject = subject,
        grade = grade,
        teachingYears = teachingYears,
        schoolType = schoolType,
        stressSource = stressSource,
        personalityType = personalityType,
        preferredCommunication = preferredCommunication,
        mbtiType = mbtiType,
        avatarUri = avatarUri,
        birthday = birthday,
        location = location,
        ethnicity = ethnicity,
        anniversaryDate = anniversaryDate,
        anniversaryName = anniversaryName,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    /**
     * 将 [UserProfileInfo]（Domain 模型）转换为 [UserProfileEntity]（数据库实体）
     */
    private fun UserProfileInfo.toEntity(): UserProfileEntity = UserProfileEntity(
        userId = userId,
        name = name,
        subject = subject,
        grade = grade,
        teachingYears = teachingYears,
        schoolType = schoolType,
        stressSource = stressSource,
        personalityType = personalityType,
        preferredCommunication = preferredCommunication,
        mbtiType = mbtiType,
        avatarUri = avatarUri,
        birthday = birthday,
        location = location,
        ethnicity = ethnicity,
        anniversaryDate = anniversaryDate,
        anniversaryName = anniversaryName,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
