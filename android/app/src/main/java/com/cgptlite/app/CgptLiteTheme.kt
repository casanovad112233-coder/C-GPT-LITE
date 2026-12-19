package com.cgptlite.app

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CrimsonEmeraldDark = darkColorScheme(
    primary = Color(0xFF35D39A),
    onPrimary = Color(0xFF002116),
    secondary = Color(0xFFFF625D),
    onSecondary = Color(0xFF2A0505),
    background = Color(0xFF0D1010),
    onBackground = Color(0xFFF1F5F3),
    surface = Color(0xFF171D1B),
    onSurface = Color(0xFFF1F5F3),
    surfaceVariant = Color(0xFF26312D),
    onSurfaceVariant = Color(0xFFC2D0C9),
    error = Color(0xFFFF716B),
    onError = Color(0xFF310B09)
)

private val EmeraldDark = darkColorScheme(
    primary = Color(0xFF55D6A5),
    onPrimary = Color(0xFF002116),
    secondary = Color(0xFFA8DCC8),
    onSecondary = Color(0xFF10372A),
    background = Color(0xFF0C1210),
    onBackground = Color(0xFFEAF4EF),
    surface = Color(0xFF17211C),
    onSurface = Color(0xFFEAF4EF),
    surfaceVariant = Color(0xFF26362E),
    onSurfaceVariant = Color(0xFFC1D3C9)
)

private val OceanDark = darkColorScheme(
    primary = Color(0xFF80CFFF),
    onPrimary = Color(0xFF00344D),
    secondary = Color(0xFFB8C8FF),
    onSecondary = Color(0xFF24345F),
    background = Color(0xFF0B111B),
    onBackground = Color(0xFFEAF1FF),
    surface = Color(0xFF151F2D),
    onSurface = Color(0xFFEAF1FF),
    surfaceVariant = Color(0xFF26364A),
    onSurfaceVariant = Color(0xFFC5D3E8)
)

private val LightNeutral = lightColorScheme(
    primary = Color(0xFF176B4A),
    onPrimary = Color.White,
    secondary = Color(0xFF8B3C38),
    onSecondary = Color.White,
    background = Color(0xFFF7F8F6),
    onBackground = Color(0xFF171C19),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF171C19),
    surfaceVariant = Color(0xFFE8EEE9),
    onSurfaceVariant = Color(0xFF414B45)
)

@Composable
fun CgptLiteTheme(
    choice: AppThemeChoice = AppThemeChoice.SYSTEM,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val colors = when (choice) {
        AppThemeChoice.SYSTEM -> if (systemDark) CrimsonEmeraldDark else LightNeutral
        AppThemeChoice.CRIMSON_EMERALD_DARK -> CrimsonEmeraldDark
        AppThemeChoice.EMERALD_DARK -> EmeraldDark
        AppThemeChoice.OCEAN_DARK -> OceanDark
        AppThemeChoice.LIGHT_NEUTRAL -> LightNeutral
    }
    MaterialTheme(colorScheme = colors, content = content)
}
