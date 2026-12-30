package com.macvan.hanzipad.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import com.macvan.hanzipad.model.CalligraphyFont
import com.macvan.hanzipad.util.FontRegistry

// Authentic Traditional Chinese Pigment Palette (中国传统色)
val XuanMoObsidian = Color(0xFF0E0E0D)      // 玄墨 - Inkstone obsidian
val ZhuYingLacquer = Color(0xFF161614)      // 竹影 - Charcoal lacquer card
val DanMoSurface = Color(0xFF21211E)        // 淡墨 - Elevated ink surface
val NiJinGold = Color(0xFFC9AB72)           // 泥金 - Antique gold leaf
val TianQingCeladon = Color(0xFF7CA092)     // 天青 - Song Ru-ware celadon jade
val ZhuShaVermilion = Color(0xFFA8352E)     // 朱砂 - Authentic cinnabar seal red
val XuanBaiIvory = Color(0xFFE8E2D5)        // 宣白 - Warm silk ivory
val GuHuiStone = Color(0xFF8C857A)          // 古灰 - Weathered scholar stone

val XuanPaperLight = Color(0xFFF4EFE4)      // 宣纸 - Handmade mulberry paper
val BaiXuanSurface = Color(0xFFFBF8F0)      // 白宣 - Pure paper card
val GuXuanVariant = Color(0xFFECE4D3)       // 古宣 - Aged paper chip
val HuiMoInk = Color(0xFF221E19)            // 徽墨 - Deep Huizhou ink
val QingSongJade = Color(0xFF366354)        // 青松 - Deep pine celadon
val GuJinGold = Color(0xFF9A763A)           // 古金 - Deep antique gold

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
        goldHairline = Color(0xFF2A2823),
        sealRed = ZhuShaVermilion,
        celadon = TianQingCeladon,
        deskBackground = Color(0xFF0A0A09)
    )
}

private val ObsidianScholarScheme = darkColorScheme(
    primary = NiJinGold,
    onPrimary = Color(0xFF16130E),
    primaryContainer = Color(0xFF332C1E),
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
    outline = Color(0xFF2E2B24),
    error = Color(0xFFE0635A)
)

private val XuanPaperScholarScheme = lightColorScheme(
    primary = Color(0xFFA32C26),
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
    onSurfaceVariant = Color(0xFF70675B),
    outline = Color(0xFFD6C9B2),
    error = Color(0xFFB3261E)
)

private fun buildTypography(fontFamily: FontFamily): Typography {
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = fontFamily),
        displayMedium = base.displayMedium.copy(fontFamily = fontFamily),
        displaySmall = base.displaySmall.copy(fontFamily = fontFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = fontFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = fontFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = fontFamily),
        titleLarge = base.titleLarge.copy(fontFamily = fontFamily),
        titleMedium = base.titleMedium.copy(fontFamily = fontFamily),
        titleSmall = base.titleSmall.copy(fontFamily = fontFamily),
        bodyLarge = base.bodyLarge.copy(fontFamily = fontFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = fontFamily),
        bodySmall = base.bodySmall.copy(fontFamily = fontFamily),
        labelLarge = base.labelLarge.copy(fontFamily = fontFamily),
        labelMedium = base.labelMedium.copy(fontFamily = fontFamily),
        labelSmall = base.labelSmall.copy(fontFamily = fontFamily)
    )
}

@Composable
fun MacVanTheme(
    darkTheme: Boolean = true,
    isChineseUi: Boolean = true,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val uiFontFamily = remember(isChineseUi) {
        if (isChineseUi) {
            // Authentic SongTi (宋体) bundled offline for the Chinese UI
            FontRegistry.getComposeFontFamily(context, CalligraphyFont.XIAOWEI_SONGTI.id)
        } else {
            // Clean serif for Vietnamese UI so all diacritics render sharply
            FontFamily.Serif
        }
    }
    val typography = remember(uiFontFamily) { buildTypography(uiFontFamily) }
    val colorScheme = if (darkTheme) ObsidianScholarScheme else XuanPaperScholarScheme
    val cultural = if (darkTheme) {
        CulturalPalette(
            isDark = true,
            goldAccent = NiJinGold,
            goldHairline = Color(0xFF2B2822),
            sealRed = ZhuShaVermilion,
            celadon = TianQingCeladon,
            deskBackground = Color(0xFF0A0A09)
        )
    } else {
        CulturalPalette(
            isDark = false,
            goldAccent = GuJinGold,
            goldHairline = Color(0xFFD5C5A7),
            sealRed = Color(0xFFA32C26),
            celadon = QingSongJade,
            deskBackground = Color(0xFFE5DCCB)
        )
    }

    CompositionLocalProvider(LocalCulturalPalette provides cultural) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
