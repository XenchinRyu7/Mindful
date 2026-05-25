package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SleekSkyBlue,
    onPrimary = SleekOnSkyBlue,
    secondary = SleekPrimaryBlue,
    onSecondary = Color.White,
    background = Color(0xFF121318),
    onBackground = Color(0xFFE2E2E6),
    surface = Color(0xFF1A1C1E),
    onSurface = Color(0xFFE2E2E6),
    outline = Color(0xFF43474E)
)

private val LightColorScheme = lightColorScheme(
    primary = SleekPrimaryBlue,
    onPrimary = Color.White,
    secondary = SleekSkyBlue,
    onSecondary = SleekOnSkyBlue,
    background = BaseSleekBackground,
    onBackground = Color(0xFF191C1E),
    surface = BaseSleekSurface,
    onSurface = BaseSleekSecondaryText,
    outline = BaseSleekBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // We enforce our highly-polished wellness theme by default to preserve direct layout matching
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
