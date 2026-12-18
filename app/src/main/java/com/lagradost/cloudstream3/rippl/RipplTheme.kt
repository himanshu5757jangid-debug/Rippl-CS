package com.lagradost.cloudstream3.rippl

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val RipplBackground = Color(0xFF000000)
val RipplSurface = Color(0xFF0E0E13)
val RipplSurfaceElevated = Color(0xFF171720)
val RipplBottomNavBackground = Color(0xFF0B0B10)
val RipplPrimary = Color(0xFF7C5CFF)
val RipplPrimaryBright = Color(0xFF9378FF)
val RipplPrimarySoft = Color(0x337C5CFF)
val RipplBorderSubtle = Color(0xFF232433)
val RipplTextPrimary = Color.White
val RipplTextSecondary = Color(0xFF9EA3B0)
val RipplStarYellow = Color(0xFFFBBF24)
val RipplSuccessGreen = Color(0xFF10B981)
val RipplErrorRed = Color(0xFFFF6B6B)

// Frosted Obsidian Glass Palette (crisp 120Hz glassmorphism with specular light edges)
val RipplGlassTop = Color(0xB8242638)
val RipplGlassMid = Color(0x9912131D)
val RipplGlassBottom = Color(0xB8090A10)

val RipplGlassNavTop = Color(0xCC1E2030)
val RipplGlassNavBottom = Color(0xD90A0B12)

val RipplGlassBorderTop = Color(0x4DFFFFFF)
val RipplGlassBorderMid = Color(0x18FFFFFF)
val RipplGlassBorderBottom = Color(0x387C5CFF)

fun Modifier.ripplGlass(
    shape: Shape = RoundedCornerShape(20.dp),
    borderWidth: Dp = 1.dp,
    elevated: Boolean = false
): Modifier {
    val fillBrush = if (elevated) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xCC2A2C40),
                Color(0xB3151724),
                Color(0xCC0D0E16)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                RipplGlassTop,
                RipplGlassMid,
                RipplGlassBottom
            )
        )
    }
    val rimBrush = Brush.verticalGradient(
        colors = listOf(
            RipplGlassBorderTop,
            RipplGlassBorderMid,
            RipplGlassBorderBottom
        )
    )
    return this
        .clip(shape)
        .background(fillBrush)
        .border(borderWidth, rimBrush, shape)
        .drawWithContent {
            drawContent()
            // Subtle inner top specular reflection line
            drawLine(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.22f),
                        Color.Transparent
                    )
                ),
                start = Offset(size.width * 0.14f, 1.dp.toPx()),
                end = Offset(size.width * 0.86f, 1.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )
        }
}

fun Modifier.ripplGlassAccent(
    shape: Shape = RoundedCornerShape(20.dp),
    borderWidth: Dp = 1.dp
): Modifier {
    val fillBrush = Brush.linearGradient(
        colors = listOf(
            RipplPrimary.copy(alpha = 0.44f),
            Color(0xA6241B4D),
            Color(0xBF141029)
        )
    )
    val rimBrush = Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.42f),
            RipplPrimaryBright.copy(alpha = 0.55f),
            RipplPrimary.copy(alpha = 0.30f)
        )
    )
    return this
        .clip(shape)
        .background(fillBrush)
        .border(borderWidth, rimBrush, shape)
}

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
