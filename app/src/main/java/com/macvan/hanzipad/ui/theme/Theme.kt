package com.macvan.hanzipad.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Authentic Traditional Chinese Pigment Palette (中国传统色)
val XuanMoObsidian = Color(0xFF111210)      // 玄墨 - Inkstone obsidian
val ZhuYingLacquer = Color(0xFF191B18)      // 竹影 - Charcoal lacquer card
val DanMoSurface = Color(0xFF232621)        // 淡墨 - Elevated ink surface
val NiJinGold = Color(0xFFC8A96E)           // 泥金 - Antique gold leaf
val NiJinGoldDim = Color(0xFF7D6944)        // 暗金 - Muted bronze-gold
val TianQingCeladon = Color(0xFF6E9487)     // 天青 - Song Ru-ware celadon jade
val ZhuShaVermilion = Color(0xFFB83B33)     // 朱砂 - Authentic cinnabar seal red
val XuanBaiIvory = Color(0xFFEDE7D9)        // 宣白 - Warm silk ivory
val GuHuiStone = Color(0xFF989182)          // 古灰 - Weathered scholar stone

val XuanPaperLight = Color(0xFFF5EFE2)      // 宣纸 - Handmade mulberry paper
val BaiXuanSurface = Color(0xFFFCF9F2)      // 白宣 - Pure paper card
val GuXuanVariant = Color(0xFFEAE1CE)       // 古宣 - Aged paper chip
val HuiMoInk = Color(0xFF1F1C18)            // 徽墨 - Deep Huizhou ink
val QingSongJade = Color(0xFF2F5D50)        // 青松 - Deep pine celadon
val GuJinGold = Color(0xFF9E7B3E)           // 古金 - Deep antique gold

data class CulturalPalette(
    val isDark: Boolean,
    val goldAccent: Color,
    val goldHairline: Color,
    val sealRed: Color,
    val celadon: Color,
    val deskBackground: Color
)

val LocalCulturalPalette = staticCompositionLocalOf {
    CulturalPalette(
        isDark = true,
        goldAccent = NiJinGold,
        goldHairline = Color(0xFF332E24),
        sealRed = ZhuShaVermilion,
        celadon = TianQingCeladon,
        deskBackground = Color(0xFF0D0E0C)
    )
}

private val ObsidianScholarScheme = darkColorScheme(
    primary = NiJinGold,
    onPrimary = Color(0xFF1A160E),
    primaryContainer = Color(0xFF352D1E),
    onPrimaryContainer = Color(0xFFF5E6C8),
    secondary = TianQingCeladon,
    onSecondary = Color(0xFF0F1F1A),
    secondaryContainer = Color(0xFF22332D),
    onSecondaryContainer = Color(0xFFCDE3DA),
    tertiary = ZhuShaVermilion,
    onTertiary = Color.White,
    background = XuanMoObsidian,
    onBackground = XuanBaiIvory,
    surface = ZhuYingLacquer,
    onSurface = XuanBaiIvory,
    surfaceVariant = DanMoSurface,
    onSurfaceVariant = GuHuiStone,
    outline = Color(0xFF353128),
    error = Color(0xFFE0635A)
)

private val XuanPaperScholarScheme = lightColorScheme(
    primary = Color(0xFF9E2A2B),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF4E1DF),
    onPrimaryContainer = Color(0xFF44100E),
    secondary = QingSongJade,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD9EAE3),
    onSecondaryContainer = Color(0xFF123027),
    tertiary = GuJinGold,
    onTertiary = Color.White,
    background = XuanPaperLight,
    onBackground = HuiMoInk,
    surface = BaiXuanSurface,
    onSurface = HuiMoInk,
    surfaceVariant = GuXuanVariant,
    onSurfaceVariant = Color(0xFF6A6154),
    outline = Color(0xFFD5C8B0),
    error = Color(0xFFB3261E)
)

@Composable
fun MacVanTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ObsidianScholarScheme else XuanPaperScholarScheme
    val cultural = if (darkTheme) {
        CulturalPalette(
            isDark = true,
            goldAccent = NiJinGold,
            goldHairline = Color(0xFF3A3326),
            sealRed = ZhuShaVermilion,
            celadon = TianQingCeladon,
            deskBackground = Color(0xFF0C0D0B)
        )
    } else {
        CulturalPalette(
            isDark = false,
            goldAccent = GuJinGold,
            goldHairline = Color(0xFFD2C1A1),
            sealRed = Color(0xFFA62B26),
            celadon = QingSongJade,
            deskBackground = Color(0xFFE8DFCE)
        )
    }

    CompositionLocalProvider(LocalCulturalPalette provides cultural) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
