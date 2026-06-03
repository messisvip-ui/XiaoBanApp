package com.xiaoban.app.data.local.converters

import androidx.room.TypeConverter
import java.util.Date

/**
 * Room 类型转换器集合
 * 提供 Room 不原生支持的类型与 SQLite 存储类型之间的转换
 */
class DateConverters {

    /**
     * Long 时间戳 → Date 对象
     */
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    /**
     * Date 对象 → Long 时间戳
     */
    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}

/**
 * 列表类型转换器
 * 提供 List<String> 与 JSON 字符串之间的序列化转换
 * 使用简单的分隔符方案，避免引入额外 JSON 库依赖
 * 如需更复杂的对象序列化，可替换为 Moshi/Gson/kotlinx.serialization
 */
class ListConverters {

    /** 分隔符，使用不可见字符避免与内容冲突 */
    private companion object {
        const val SEPARATOR = "|||"
    }

    /**
     * String → List<String>
     * 空字符串返回空列表
     */
    @TypeConverter
    fun fromStringList(value: String?): List<String> {
        if (value.isNullOrEmpty()) return emptyList()
        return value.split(SEPARATOR)
    }

    /**
     * List<String> → String
     * 空列表返回空字符串
     */
    @TypeConverter
    fun toStringList(list: List<String>?): String {
        if (list.isNullOrEmpty()) return ""
        return list.joinToString(SEPARATOR)
    }

    /**
     * String → List<Int>
     */
    @TypeConverter
    fun fromIntList(value: String?): List<Int> {
        if (value.isNullOrEmpty()) return emptyList()
        return value.split(SEPARATOR).mapNotNull { it.toIntOrNull() }
    }

    /**
     * List<Int> → String
     */
    @TypeConverter
    fun toIntList(list: List<Int>?): String {
        if (list.isNullOrEmpty()) return ""
        return list.joinToString(SEPARATOR)
    }
}
