package com.cgptlite.app

import android.content.Context

enum class AppThemeChoice {
    SYSTEM,
    CRIMSON_EMERALD_DARK,
    EMERALD_DARK,
    OCEAN_DARK,
    LIGHT_NEUTRAL
}

class ThemePreferenceStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "cgpt_local_settings", Context.MODE_PRIVATE
    )

    fun read(): AppThemeChoice {
        val stored = preferences.getString(KEY_THEME, AppThemeChoice.SYSTEM.name)
        return stored?.let { runCatching { AppThemeChoice.valueOf(it) }.getOrNull() }
            ?: AppThemeChoice.SYSTEM
    }

    fun write(choice: AppThemeChoice) {
        check(preferences.edit().putString(KEY_THEME, choice.name).commit()) {
            "Could not save the theme preference."
        }
    }

    private companion object {
        const val KEY_THEME = "app_theme"
    }
}
