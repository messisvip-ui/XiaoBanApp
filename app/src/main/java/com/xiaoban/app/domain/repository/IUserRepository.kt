package com.xiaoban.app.domain.repository

import com.xiaoban.app.domain.model.UserProfileInfo
import kotlinx.coroutines.flow.Flow

/**
 * 用户仓库接口（Domain 层）
 *
 * 定义教师用户档案的数据操作契约，包括获取、保存和更新用户信息。
 *
 * 实现类 [UserRepositoryImpl] 负责协调 UserProfileDao 完成具体操作。
 */
interface IUserRepository {

    /**
     * 获取当前用户档案（响应式监听）
     *
     * 应用中通常只有一个本地用户，因此返回第一条记录。
     * 使用 Flow 实时监听，用户信息更新时自动刷新 UI。
     *
     * @return 用户档案的 Flow，如果尚未创建则发射 null
     */
    fun getUserProfile(): Flow<UserProfileInfo?>

    /**
     * 保存用户档案
     *
     * 插入或完整更新用户档案（REPLACE 策略）。
     * 通常在首次注册或完整编辑后调用。
     *
     * @param profile 用户档案信息
     */
    suspend fun saveUserProfile(profile: UserProfileInfo)

    /**
     * 部分更新用户档案
     *
     * 仅更新传入的非 null 字段，null 值表示不修改该字段。
     * 适用于设置页面中单独修改某项信息的场景。
     *
     * @param name 姓名或昵称（null 表示不修改）
     * @param subject 任教学科（null 表示不修改）
     * @param grade 任教年级（null 表示不修改）
     * @param teachingYears 教龄（null 表示不修改）
     * @param schoolType 学校类型（null 表示不修改）
     * @param stressSource 压力来源（null 表示不修改）
     * @param personalityType 性格类型（null 表示不修改）
     * @param preferredCommunication 沟通偏好（null 表示不修改）
     */
    suspend fun updateUserProfile(
        name: String? = null,
        subject: String? = null,
        grade: String? = null,
        teachingYears: Int? = null,
        schoolType: String? = null,
        stressSource: String? = null,
        personalityType: String? = null,
        preferredCommunication: String? = null,
        mbtiType: String? = null,
        birthday: String? = null,
        location: String? = null,
        ethnicity: String? = null,
        anniversaryDate: String? = null,
        anniversaryName: String? = null,
        avatarUri: String? = null
    )

    /**
     * 更新用户MBTI人格类型
     */
    suspend fun updateMbtiType(mbtiType: String?)
}
