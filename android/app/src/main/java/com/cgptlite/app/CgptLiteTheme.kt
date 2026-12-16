package com.cgptlite.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CgptLiteColors = darkColorScheme(
    primary = Color(0xFFD6FF4A),
    onPrimary = Color(0xFF142000),
    secondary = Color(0xFFE7D7C1),
    onSecondary = Color(0xFF142000),
    background = Color(0xFF10140F),
    onBackground = Color(0xFFE7F0DF),
    surface = Color(0xFF1A2118),
    onSurface = Color(0xFFE7F0DF),
    surfaceVariant = Color(0xFF1A2118),
    onSurfaceVariant = Color(0xFFE7D7C1),
    error = Color(0xFFFF6B5A),
    onError = Color(0xFF10140F),
)

@Composable
fun CgptLiteTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = CgptLiteColors, content = content)
}
