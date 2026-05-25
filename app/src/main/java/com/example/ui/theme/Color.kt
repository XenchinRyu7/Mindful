package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Base statics used exclusively to initialize LightColorScheme in Theme.kt
val BaseSleekBackground = Color(0xFFFDFBFF)
val BaseSleekSurface = Color(0xFFF2F0F4)
val BaseSleekBorder = Color(0xFFE0E2EC)
val BaseSleekSecondaryText = Color(0xFF41484D)

// Dynamic theme resolution tokens that compile into composable queries
val SleekBackground: Color @Composable get() = MaterialTheme.colorScheme.background
val SleekSurface: Color @Composable get() = MaterialTheme.colorScheme.surface
val SleekBorder: Color @Composable get() = MaterialTheme.colorScheme.outline
val SleekSecondaryText: Color @Composable get() = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
val SleekTextDark: Color @Composable get() = MaterialTheme.colorScheme.onBackground

val SleekPrimaryBlue = Color(0xFF0061A4)
val SleekSkyBlue = Color(0xFFD1E4FF)
val SleekOnSkyBlue = Color(0xFF001D34)

// Pastel UI Block Accent Colors (Matches User Diagram)
val PastelLavender = Color(0xFFD5D7FF)
val PastelGold = Color(0xFFF5E3A9)
val PastelGreen = Color(0xFFC2ECE4)
val PastelPeach = Color(0xFFF9D6D6)
val BreatheBlue = Color(0xFF0061A4)

// Extra soft colors
val SoftLightGray = Color(0xFFFDFCFF)
val NeutralAccent = Color(0xFF9EA3A7)

