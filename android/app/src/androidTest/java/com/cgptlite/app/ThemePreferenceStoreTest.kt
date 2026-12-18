package com.cgptlite.app

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemePreferenceStoreTest {
    private val context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun selectedThemeSurvivesStoreRecreation() {
        val preferences = context.getSharedPreferences("cgpt_local_settings", Context.MODE_PRIVATE)
        preferences.edit().clear().commit()

        try {
            val firstStore = ThemePreferenceStore(context)
            assertEquals(AppThemeChoice.SYSTEM, firstStore.read())

            firstStore.write(AppThemeChoice.OCEAN_DARK)

            // A fresh store models a new app process reading the persisted preference.
            assertEquals(AppThemeChoice.OCEAN_DARK, ThemePreferenceStore(context).read())
        } finally {
            preferences.edit().clear().commit()
        }
    }

    @Test
    fun unknownStoredThemeFallsBackToSystem() {
        val preferences = context.getSharedPreferences("cgpt_local_settings", Context.MODE_PRIVATE)
        preferences.edit().putString("app_theme", "REMOVED_THEME").commit()

        try {
            assertEquals(AppThemeChoice.SYSTEM, ThemePreferenceStore(context).read())
        } finally {
            preferences.edit().clear().commit()
        }
    }
}
