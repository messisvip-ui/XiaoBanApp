package com.xiaoban.app.ui.theme

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Reactive theme manager.
 * Wraps ThemePreferences so the active theme flows through the app
 * without requiring a restart.
 */
object ThemeManager {
    private val _themeId = MutableStateFlow<String?>(null)
    val themeId: StateFlow<String?> = _themeId

    fun init(context: Context) {
        val saved = ThemePreferences.load(context)
        if (_themeId.value == null) {
            _themeId.value = saved
        }
    }

    fun apply(context: Context, themeId: String) {
        ThemePreferences.save(context, themeId)
        _themeId.value = themeId
    }
}
