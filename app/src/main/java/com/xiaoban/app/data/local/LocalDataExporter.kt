package com.xiaoban.app.data.local

import android.content.Context
import android.content.SharedPreferences
import android.database.Cursor
import android.os.Environment
import android.util.Base64
import androidx.sqlite.db.SupportSQLiteDatabase
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 本地数据导出工具。
 *
 * 将 Room 数据库中的核心表导出为 JSON 文件。敏感设置不会明文导出。
 */
@Singleton
class LocalDataExporter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: AppDatabase,
    private val prefs: SharedPreferences
) {

    fun exportToJsonFile(): File {
        val exportedAt = System.currentTimeMillis()
        val root = JSONObject()
            .put("app", "小伴")
            .put("schemaVersion", database.openHelper.readableDatabase.version)
            .put("exportedAt", exportedAt)
            .put("settings", buildSafeSettingsJson())
            .put("tables", exportTables(database.openHelper.readableDatabase))

        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
            ?: context.filesDir
        if (!dir.exists()) {
            dir.mkdirs()
        }

        val timeText = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date(exportedAt))
        val file = File(dir, "xiaoban-export-$timeText.json")
        file.writeText(root.toString(2), Charsets.UTF_8)
        return file
    }

    private fun exportTables(db: SupportSQLiteDatabase): JSONObject {
        val tables = JSONObject()
        TABLE_NAMES.forEach { tableName ->
            tables.put(tableName, queryTable(db, tableName))
        }
        return tables
    }

    private fun queryTable(
        db: SupportSQLiteDatabase,
        tableName: String
    ): JSONArray {
        val rows = JSONArray()
        val cursor = db.query("SELECT * FROM $tableName")
        cursor.use {
            while (it.moveToNext()) {
                rows.put(cursorRowToJson(it))
            }
        }
        return rows
    }

    private fun cursorRowToJson(cursor: Cursor): JSONObject {
        val row = JSONObject()
        for (index in 0 until cursor.columnCount) {
            val name = cursor.getColumnName(index)
            val value: Any? = when (cursor.getType(index)) {
                Cursor.FIELD_TYPE_NULL -> JSONObject.NULL
                Cursor.FIELD_TYPE_INTEGER -> cursor.getLong(index)
                Cursor.FIELD_TYPE_FLOAT -> cursor.getDouble(index)
                Cursor.FIELD_TYPE_STRING -> cursor.getString(index)
                Cursor.FIELD_TYPE_BLOB -> Base64.encodeToString(cursor.getBlob(index), Base64.NO_WRAP)
                else -> JSONObject.NULL
            }
            row.put(name, value)
        }
        return row
    }

    private fun buildSafeSettingsJson(): JSONObject {
        return JSONObject()
            .put("apiKeyConfigured", prefs.getString("api_key", "").orEmpty().isNotBlank())
            .put("baseUrl", prefs.getString("base_url", "https://api.deepseek.com/"))
            .put("modelName", prefs.getString("model_name", "deepseek-v4-flash"))
            .put("modelSupportsImage", prefs.getBoolean("model_supports_image", false))
            .put("modelSupportsAudio", prefs.getBoolean("model_supports_audio", false))
            .put("petReminderEnabled", prefs.getBoolean("pet_reminder_enabled", true))
    }

    companion object {
        private val TABLE_NAMES = listOf(
            "user_profile",
            "pet",
            "care_record",
            "chat_message",
            "chat_summary",
            "key_memory",
            "mood_entry",
            "achievement",
            "pet_accessory",
            "offline_preset"
        )
    }
}
