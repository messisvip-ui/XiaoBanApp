package com.xiaoban.app.ui.theme

import android.content.Context

object ThemePreferences {
    private const val PREFS_NAME = "xiaoban_prefs"
    private const val KEY_THEME_ID = "theme_id"
    val DEFAULT_THEME_ID = XiaoBanThemePresets.WARM_ORANGE

    fun save(context: Context, themeId: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_THEME_ID, themeId)
            .apply()
    }

    fun load(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_THEME_ID, DEFAULT_THEME_ID)
            ?: DEFAULT_THEME_ID
}
