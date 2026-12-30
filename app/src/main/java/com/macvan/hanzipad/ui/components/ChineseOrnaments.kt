package com.macvan.hanzipad.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.macvan.hanzipad.model.CalligraphyFont
import com.macvan.hanzipad.ui.theme.LocalCulturalPalette
import com.macvan.hanzipad.util.FontRegistry

/**
 * 100% original Song-Dynasty Moon-Window & Celadon Bamboo artwork
 * painted natively on Compose Canvas for the Daily Calligraphy Hero Banner.
 */
@Composable
fun BambooMoonArtwork(
    modifier: Modifier = Modifier
) {
    val cultural = LocalCulturalPalette.current
    val gold = cultural.goldAccent
    val celadon = cultural.celadon
    val sealRed = cultural.sealRed

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val radius = minOf(w, h) * 0.42f
        val center = Offset(w * 0.5f, h * 0.5f)

        // Soft glowing moon-window wash
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    gold.copy(alpha = if (cultural.isDark) 0.16f else 0.18f),
                    celadon.copy(alpha = 0.06f),
                    Color.Transparent
                ),
                center = center,
                radius = radius * 1.15f
            ),
            radius = radius * 1.15f,
            center = center
        )

        // Double antique gold moon-window ring (花窗圆月)
        drawCircle(
            color = gold.copy(alpha = 0.55f),
            radius = radius,
            center = center,
            style = Stroke(width = 2.2f)
        )
        drawCircle(
            color = gold.copy(alpha = 0.25f),
            radius = radius * 0.90f,
            center = center,
            style = Stroke(width = 1.0f)
        )

        // Subtle Mi-zi-ge crosshair inside the moon window
        val gridAlpha = 0.14f
        drawLine(
            color = gold.copy(alpha = gridAlpha),
            start = Offset(center.x - radius * 0.72f, center.y),
            end = Offset(center.x + radius * 0.72f, center.y),
            strokeWidth = 1f
        )
        drawLine(
            color = gold.copy(alpha = gridAlpha),
            start = Offset(center.x, center.y - radius * 0.72f),
            end = Offset(center.x, center.y + radius * 0.72f),
            strokeWidth = 1f
        )

        // Graceful celadon-ink bamboo culms (青竹)
        val culm1 = Path().apply {
            moveTo(center.x - radius * 0.28f, center.y + radius * 0.85f)
            quadraticTo(
                center.x - radius * 0.18f,
                center.y + radius * 0.10f,
                center.x - radius * 0.04f,
                center.y - radius * 0.78f
            )
        }
        drawPath(
            path = culm1,
            color = celadon.copy(alpha = 0.85f),
            style = Stroke(width = 4.2f, cap = StrokeCap.Round)
        )

        val culm2 = Path().apply {
            moveTo(center.x + radius * 0.12f, center.y + radius * 0.88f)
            quadraticTo(
                center.x + radius * 0.20f,
                center.y + radius * 0.25f,
                center.x + radius * 0.34f,
                center.y - radius * 0.55f
            )
        }
        drawPath(
            path = culm2,
            color = celadon.copy(alpha = 0.52f),
            style = Stroke(width = 2.8f, cap = StrokeCap.Round)
        )

        // Bamboo nodes (竹节)
        drawLine(
            color = gold.copy(alpha = 0.75f),
            start = Offset(center.x - radius * 0.22f, center.y + radius * 0.28f),
            end = Offset(center.x - radius * 0.11f, center.y + radius * 0.26f),
            strokeWidth = 2.2f
        )
        drawLine(
            color = gold.copy(alpha = 0.75f),
            start = Offset(center.x - radius * 0.15f, center.y - radius * 0.22f),
            end = Offset(center.x - radius * 0.04f, center.y - radius * 0.24f),
            strokeWidth = 2.2f
        )

        // Stylized ink-wash bamboo leaves (竹叶)
        fun drawLeaf(start: Offset, ctrl: Offset, tip: Offset, color: Color) {
            val leaf = Path().apply {
                moveTo(start.x, start.y)
                quadraticTo(ctrl.x, ctrl.y - 5f, tip.x, tip.y)
                quadraticTo(ctrl.x, ctrl.y + 6f, start.x, start.y)
                close()
            }
            drawPath(leaf, color = color)
        }

        drawLeaf(
            start = Offset(center.x - radius * 0.14f, center.y - radius * 0.22f),
            ctrl = Offset(center.x - radius * 0.45f, center.y - radius * 0.35f),
            tip = Offset(center.x - radius * 0.72f, center.y - radius * 0.16f),
            color = celadon.copy(alpha = 0.90f)
        )
        drawLeaf(
            start = Offset(center.x - radius * 0.14f, center.y - radius * 0.22f),
            ctrl = Offset(center.x - radius * 0.42f, center.y - radius * 0.56f),
            tip = Offset(center.x - radius * 0.58f, center.y - radius * 0.62f),
            color = gold.copy(alpha = 0.65f)
        )
        drawLeaf(
            start = Offset(center.x + radius * 0.22f, center.y - radius * 0.10f),
            ctrl = Offset(center.x + radius * 0.52f, center.y - radius * 0.28f),
            tip = Offset(center.x + radius * 0.75f, center.y - radius * 0.06f),
            color = celadon.copy(alpha = 0.75f)
        )
        drawLeaf(
            start = Offset(center.x - radius * 0.08f, center.y - radius * 0.50f),
            ctrl = Offset(center.x + radius * 0.24f, center.y - radius * 0.62f),
            tip = Offset(center.x + radius * 0.46f, center.y - radius * 0.46f),
            color = gold.copy(alpha = 0.78f)
        )

        // Authentic tiny vermilion scholar seal square (朱砂印章)
        val sealSize = radius * 0.26f
        val sealLeft = center.x + radius * 0.46f
        val sealTop = center.y + radius * 0.38f
        drawRect(
            color = sealRed,
            topLeft = Offset(sealLeft, sealTop),
            size = androidx.compose.ui.geometry.Size(sealSize, sealSize)
        )
        drawRect(
            color = Color(0xFFFAF4E6).copy(alpha = 0.75f),
            topLeft = Offset(sealLeft + 2.5f, sealTop + 2.5f),
            size = androidx.compose.ui.geometry.Size(sealSize - 5f, sealSize - 5f),
            style = Stroke(width = 1.2f)
        )
    }
}

/**
 * Miniature Chinese cinnabar scholar seal badge (印章) for calligraphy style tags.
 */
@Composable
fun ScholarSealBadge(
    char: String,
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cultural = LocalCulturalPalette.current
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(4.dp),
        color = cultural.sealRed,
        border = BorderStroke(1.dp, Color(0xFFF5E6C8).copy(alpha = 0.55f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = char,
                color = Color(0xFFFAF4E6),
                fontFamily = FontRegistry.getComposeFontFamily(context, CalligraphyFont.MASHANZHENG_BRUSH.id),
                fontSize = (size.value * 0.54f).sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Delicate Song-Dynasty gold corner brackets (回纹角饰) framing scholarly cards.
 */
@Composable
fun CornerOrnamentOverlay(
    modifier: Modifier = Modifier,
    color: Color = LocalCulturalPalette.current.goldAccent.copy(alpha = 0.45f)
) {
    Canvas(modifier = modifier.padding(6.dp)) {
        val len = 14f
        val stroke = 1.6f
        val w = size.width
        val h = size.height

        // Top-left
        drawLine(color, Offset(0f, 0f), Offset(len, 0f), stroke)
        drawLine(color, Offset(0f, 0f), Offset(0f, len), stroke)
        // Top-right
        drawLine(color, Offset(w, 0f), Offset(w - len, 0f), stroke)
        drawLine(color, Offset(w, 0f), Offset(w, len), stroke)
        // Bottom-left
        drawLine(color, Offset(0f, h), Offset(len, h), stroke)
        drawLine(color, Offset(0f, h), Offset(0f, h - len), stroke)
        // Bottom-right
        drawLine(color, Offset(w, h), Offset(w - len, h), stroke)
        drawLine(color, Offset(w, h), Offset(w, h - len), stroke)
    }
}
