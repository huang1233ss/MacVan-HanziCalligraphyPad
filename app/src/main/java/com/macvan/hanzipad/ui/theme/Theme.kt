package com.macvan.hanzipad.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CinnabarRed = Color(0xFF9E2A2B)
val CinnabarLight = Color(0xFFF6E3E2)
val XuanPaperBg = Color(0xFFF7F2E7)
val WarmSurface = Color(0xFFFFFCF5)
val WarmSurfaceVariant = Color(0xFFEDE5D5)
val InkBlack = Color(0xFF1F1B16)
val InkMuted = Color(0xFF5F564B)
val BambooAccent = Color(0xFF2F5D50)

private val MacVanColorScheme = lightColorScheme(
    primary = CinnabarRed,
    onPrimary = Color.White,
    primaryContainer = CinnabarLight,
    onPrimaryContainer = Color(0xFF410E0B),
    secondary = BambooAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD6EAE2),
    onSecondaryContainer = Color(0xFF103329),
    background = XuanPaperBg,
    onBackground = InkBlack,
    surface = WarmSurface,
    onSurface = InkBlack,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = InkMuted,
    outline = Color(0xFFD4C9B8)
)

@Composable
fun MacVanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MacVanColorScheme,
        content = content
    )
}
