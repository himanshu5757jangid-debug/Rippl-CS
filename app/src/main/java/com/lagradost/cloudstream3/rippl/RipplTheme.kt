package com.lagradost.cloudstream3.rippl

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val RipplBackground = Color(0xFF000000)
val RipplSurface = Color(0xFF0E0E13)
val RipplSurfaceElevated = Color(0xFF171720)
val RipplBottomNavBackground = Color(0xFF0B0B10)
val RipplPrimary = Color(0xFF7C5CFF)
val RipplPrimaryBright = Color(0xFF6B4EFF)
val RipplPrimarySoft = Color(0x267C5CFF)
val RipplBorderSubtle = Color(0xFF1F1F2B)
val RipplTextPrimary = Color.White
val RipplTextSecondary = Color(0xFF969BA7)
val RipplStarYellow = Color(0xFFFBBF24)
val RipplSuccessGreen = Color(0xFF10B981)
val RipplErrorRed = Color(0xFFFF6B6B)

private val RipplDarkColorScheme = darkColorScheme(
    primary = RipplPrimary,
    onPrimary = Color.White,
    secondary = RipplPrimaryBright,
    onSecondary = Color.White,
    background = RipplBackground,
    onBackground = RipplTextPrimary,
    surface = RipplSurface,
    onSurface = RipplTextPrimary,
    surfaceVariant = RipplSurfaceElevated,
    onSurfaceVariant = RipplTextSecondary,
    outline = RipplBorderSubtle
)

@Composable
fun RipplTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RipplDarkColorScheme,
        content = content
    )
}
