package com.xiaoban.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 教师用户信息实体
 * 存储教师的基本信息、教学背景和心理疗愈偏好设置
 */
@Entity(tableName = "user_profile")
data class UserProfileEntity(
    /** 用户唯一标识 (UUID) */
    @PrimaryKey
    @ColumnInfo(name = "user_id")
    val userId: String,

    /** 姓名或昵称 */
    @ColumnInfo(name = "name")
    val name: String,

    /** 任教学科（语文/数学/英语等） */
    @ColumnInfo(name = "subject")
    val subject: String? = null,

    /** 任教年级（一年级/高一等） */
    @ColumnInfo(name = "grade")
    val grade: String? = null,

    /** 教龄（年） */
    @ColumnInfo(name = "teaching_years")
    val teachingYears: Int? = null,

    /** 学校类型：公立/私立/特殊 */
    @ColumnInfo(name = "school_type")
    val schoolType: String? = null,

    /** 当前最大压力来源 */
    @ColumnInfo(name = "stress_source")
    val stressSource: String? = null,

    /** 性格自评：内向/外向/中性 */
    @ColumnInfo(name = "personality_type")
    val personalityType: String? = null,

    /** MBTI人格类型：INTJ/INTP/ENTJ/ENTP等16种 */
    @ColumnInfo(name = "mbti_type")
    val mbtiType: String? = null,

    /** 喜欢的沟通方式：直接建议/先倾听再建议/纯倾听 */
    @ColumnInfo(name = "preferred_communication")
    val preferredCommunication: String? = null,

    /** 头像本地路径 */
    @ColumnInfo(name = "avatar_uri")
    val avatarUri: String? = null,

    /** 生日（格式 "MM-dd"） */
    @ColumnInfo(name = "birthday")
    val birthday: String? = null,

    /** 居住地 */
    @ColumnInfo(name = "location")
    val location: String? = null,

    /** 民族 */
    @ColumnInfo(name = "ethnicity")
    val ethnicity: String? = null,

    /** 纪念日日期（格式 "MM-dd"） */
    @ColumnInfo(name = "anniversary_date")
    val anniversaryDate: String? = null,

    /** 纪念日名称 */
    @ColumnInfo(name = "anniversary_name")
    val anniversaryName: String? = null,

    /** 创建时间戳（毫秒） */
    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    /** 最后更新时间戳（毫秒） */
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)
