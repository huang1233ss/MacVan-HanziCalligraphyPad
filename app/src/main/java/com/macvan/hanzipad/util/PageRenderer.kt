package com.macvan.hanzipad.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import com.macvan.hanzipad.model.BrushType
import com.macvan.hanzipad.model.GridStyle
import com.macvan.hanzipad.model.InkStroke
import com.macvan.hanzipad.model.PageDocument
import com.macvan.hanzipad.model.TextAlignMode
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

object PageRenderer {

    data class GridMetrics(
        val left: Float,
        val top: Float,
        val cellSize: Float,
        val cols: Int,
        val rows: Int
    ) {
        val right: Float get() = left + cellSize * cols
        val bottom: Float get() = top + cellSize * rows
    }

    fun computeGridMetrics(width: Float, height: Float, page: PageDocument): GridMetrics {
        val padX = width * 0.055f
        val topHeader = if (page.title.isNotBlank()) height * 0.075f else height * 0.045f
        val bottomPad = height * 0.045f
        val availW = max(1f, width - padX * 2f)
        val availH = max(1f, height - topHeader - bottomPad)

        val cols = page.columns.coerceIn(4, 14)
        val rows = page.rows.coerceIn(4, 16)
        val cellSize = min(availW / cols, availH / rows)
        val totalW = cellSize * cols
        val totalH = cellSize * rows
        val startX = (width - totalW) / 2f
        val startY = topHeader + (availH - totalH) / 2f

        return GridMetrics(startX, startY, cellSize, cols, rows)
    }

    fun renderPage(
        context: Context,
        canvas: Canvas,
        width: Float,
        height: Float,
        page: PageDocument,
        pageIndex: Int? = null,
        totalPages: Int? = null,
        activeStroke: InkStroke? = null
    ) {
        val theme = page.paperTheme
        val bgPaint = Paint().apply {
            color = theme.backgroundArgb.toInt()
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, width, height, bgPaint)

        // Subtle outer ornamental frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.gridGuideArgb.toInt()
            alpha = 110
            style = Paint.Style.STROKE
            strokeWidth = max(1f, width * 0.0018f)
        }
        val frameInset = width * 0.025f
        canvas.drawRect(
            frameInset,
            frameInset,
            width - frameInset,
            height - frameInset,
            framePaint
        )

        val metrics = computeGridMetrics(width, height, page)

        // Optional Page Header (Word-style document header)
        if (page.title.isNotBlank()) {
            val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.defaultInkArgb.toInt()
                alpha = 190
                textSize = max(14f, width * 0.022f)
                typeface = FontRegistry.getTypeface(context, page.fontId)
                textAlign = Paint.Align.LEFT
            }
            canvas.drawText(page.title, metrics.left, metrics.top - width * 0.018f, headerPaint)
        }

        // Optional Page Footer number
        if (pageIndex != null && totalPages != null) {
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.defaultInkArgb.toInt()
                alpha = 120
                textSize = max(11f, width * 0.016f)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                "${pageIndex + 1} / $totalPages",
                width / 2f,
                height - frameInset * 0.35f,
                footerPaint
            )
        }

        // 1. Draw Grid (Mi-zi-ge / Tian-zi-ge / Hui-gong-ge / Jiu-gong-ge)
        if (page.gridStyle != GridStyle.BLANK) {
            drawGrid(canvas, metrics, page)
        }

        // 2. Draw Typed Chinese Text aligned into cells
        if (page.text.isNotEmpty()) {
            drawTextInGrid(context, canvas, metrics, page)
        }

        // 3. Draw all saved ink strokes
        for (stroke in page.strokes) {
            drawStroke(canvas, stroke, width, height)
        }

        // 4. Draw current active stroke
        if (activeStroke != null) {
            drawStroke(canvas, activeStroke, width, height)
        }
    }

    private fun drawGrid(canvas: Canvas, m: GridMetrics, page: PageDocument) {
        val theme = page.paperTheme
        val borderStroke = max(1.2f, m.cellSize * 0.018f)
        val guideStroke = max(0.8f, m.cellSize * 0.011f)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.gridLineArgb.toInt()
            style = Paint.Style.STROKE
            strokeWidth = borderStroke
        }

        val dashLen = max(4f, m.cellSize * 0.06f)
        val gapLen = max(3f, m.cellSize * 0.045f)
        val guidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.gridGuideArgb.toInt()
            style = Paint.Style.STROKE
            strokeWidth = guideStroke
            pathEffect = DashPathEffect(floatArrayOf(dashLen, gapLen), 0f)
        }

        val solidGuidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.gridGuideArgb.toInt()
            style = Paint.Style.STROKE
            strokeWidth = guideStroke
        }

        for (r in 0 until m.rows) {
            val top = m.top + r * m.cellSize
            val bottom = top + m.cellSize
            val midY = (top + bottom) / 2f

            for (c in 0 until m.cols) {
                val left = m.left + c * m.cellSize
                val right = left + m.cellSize
                val midX = (left + right) / 2f

                // Outer cell square
                canvas.drawRect(left, top, right, bottom, borderPaint)

                when (page.gridStyle) {
                    GridStyle.MI_ZI_GE -> {
                        // Cross dashed lines
                        canvas.drawLine(midX, top, midX, bottom, guidePaint)
                        canvas.drawLine(left, midY, right, midY, guidePaint)
                        // Diagonal dashed lines (defining feature of 米字格)
                        canvas.drawLine(left, top, right, bottom, guidePaint)
                        canvas.drawLine(right, top, left, bottom, guidePaint)
                    }
                    GridStyle.TIAN_ZI_GE -> {
                        canvas.drawLine(midX, top, midX, bottom, guidePaint)
                        canvas.drawLine(left, midY, right, midY, guidePaint)
                    }
                    GridStyle.HUI_GONG_GE -> {
                        val insetX = m.cellSize * 0.22f
                        val insetY = m.cellSize * 0.16f
                        canvas.drawRect(
                            left + insetX,
                            top + insetY,
                            right - insetX,
                            bottom - insetY,
                            solidGuidePaint
                        )
                    }
                    GridStyle.JIU_GONG_GE -> {
                        val third = m.cellSize / 3f
                        canvas.drawLine(left + third, top, left + third, bottom, guidePaint)
                        canvas.drawLine(left + third * 2f, top, left + third * 2f, bottom, guidePaint)
                        canvas.drawLine(left, top + third, right, top + third, guidePaint)
                        canvas.drawLine(left, top + third * 2f, right, top + third * 2f, guidePaint)
                    }
                    GridStyle.BLANK -> Unit
                }
            }
        }

        // Slightly thicker outer perimeter around whole grid block
        val outerPaint = Paint(borderPaint).apply {
            strokeWidth = borderStroke * 1.55f
        }
        canvas.drawRect(m.left, m.top, m.right, m.bottom, outerPaint)
    }

    private fun drawTextInGrid(
        context: Context,
        canvas: Canvas,
        m: GridMetrics,
        page: PageDocument
    ) {
        val typeface = FontRegistry.getTypeface(context, page.fontId)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            color = page.textColorArgb.toInt()
            alpha = (page.textOpacity.coerceIn(0.08f, 1.0f) * 255).toInt()
            textSize = m.cellSize * page.textScale.coerceIn(0.45f, 0.96f)
            textAlign = Paint.Align.CENTER
            isFakeBoldText = page.isBold
            textSkewX = if (page.isItalic) -0.22f else 0f
        }

        val underlinePaint = if (page.isUnderline) {
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = page.textColorArgb.toInt()
                alpha = (page.textOpacity.coerceIn(0.08f, 1.0f) * 230).toInt()
                strokeWidth = max(1.5f, m.cellSize * 0.03f)
            }
        } else null

        val fontMetrics = textPaint.fontMetrics
        val textVerticalOffset = -(fontMetrics.ascent + fontMetrics.descent) / 2f

        // Wrap paragraphs into visual rows of at most m.cols characters
        val visualLines = mutableListOf<String>()
        val paragraphs = page.text.replace("\r\n", "\n").split("\n")
        for (para in paragraphs) {
            if (para.isEmpty()) {
                visualLines.add("")
                continue
            }
            var idx = 0
            while (idx < para.length) {
                val end = min(idx + m.cols, para.length)
                visualLines.add(para.substring(idx, end))
                idx = end
            }
        }

        val maxLines = min(visualLines.size, m.rows)
        for (r in 0 until maxLines) {
            val line = visualLines[r]
            if (line.isEmpty()) continue

            val startCol = when (page.textAlign) {
                TextAlignMode.LEFT -> 0
                TextAlignMode.CENTER -> ((m.cols - line.length) / 2).coerceAtLeast(0)
                TextAlignMode.RIGHT -> (m.cols - line.length).coerceAtLeast(0)
            }

            val cellTop = m.top + r * m.cellSize
            val centerY = cellTop + m.cellSize / 2f

            for (i in line.indices) {
                val col = startCol + i
                if (col >= m.cols) break
                val ch = line[i]
                if (ch == ' ' || ch == '\t') continue

                val cellLeft = m.left + col * m.cellSize
                val centerX = cellLeft + m.cellSize / 2f
                canvas.drawText(ch.toString(), centerX, centerY + textVerticalOffset, textPaint)

                if (underlinePaint != null) {
                    val uy = cellTop + m.cellSize * 0.90f
                    canvas.drawLine(
                        cellLeft + m.cellSize * 0.12f,
                        uy,
                        cellLeft + m.cellSize * 0.88f,
                        uy,
                        underlinePaint
                    )
                }
            }
        }
    }

    fun drawStroke(canvas: Canvas, stroke: InkStroke, width: Float, height: Float) {
        val pts = stroke.points
        if (pts.isEmpty()) return

        val baseWidth = max(1.5f, stroke.baseWidthRatio * min(width, height))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = stroke.colorArgb.toInt()
            style = Paint.Style.FILL
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            when (stroke.brushType) {
                BrushType.CALLIGRAPHY_BRUSH -> alpha = 245
                BrushType.FOUNTAIN_PEN -> alpha = 255
                BrushType.PENCIL -> alpha = 185
                BrushType.HIGHLIGHTER -> alpha = 85
            }
        }

        if (pts.size == 1) {
            val p = pts[0]
            val r = computeRadius(baseWidth, p.pressure, 0f, stroke.brushType)
            canvas.drawCircle(p.x * width, p.y * height, r, paint)
            return
        }

        if (stroke.brushType == BrushType.HIGHLIGHTER) {
            val linePaint = Paint(paint).apply {
                style = Paint.Style.STROKE
                strokeWidth = baseWidth * 2.4f
                strokeCap = Paint.Cap.SQUARE
            }
            for (i in 0 until pts.size - 1) {
                val a = pts[i]
                val b = pts[i + 1]
                canvas.drawLine(a.x * width, a.y * height, b.x * width, b.y * height, linePaint)
            }
            return
        }

        // Calligraphy variable-width tapered rendering with interpolated circles/capsules
        val minDim = min(width, height)
        var prevRadius = computeRadius(baseWidth, pts[0].pressure, 0f, stroke.brushType)
        val linePaint = Paint(paint).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }

        for (i in 0 until pts.size - 1) {
            val p0 = pts[i]
            val p1 = pts[i + 1]
            val x0 = p0.x * width
            val y0 = p0.y * height
            val x1 = p1.x * width
            val y1 = p1.y * height

            val dist = hypot(x1 - x0, y1 - y0)
            val normSpeed = (dist / max(1f, minDim * 0.015f)).coerceIn(0f, 3f)
            val targetRadius = computeRadius(baseWidth, p1.pressure, normSpeed, stroke.brushType)

            // Smooth radius transition for authentic brush feel
            val smoothedRadius = prevRadius * 0.65f + targetRadius * 0.35f

            // Taper start and end tips slightly for CALLIGRAPHY_BRUSH
            val tipFactor = if (stroke.brushType == BrushType.CALLIGRAPHY_BRUSH && i >= pts.size - 3) {
                0.78f
            } else 1.0f

            linePaint.strokeWidth = max(1.2f, smoothedRadius * 2f * tipFactor)
            canvas.drawLine(x0, y0, x1, y1, linePaint)
            prevRadius = smoothedRadius
        }
    }

    private fun computeRadius(
        baseWidth: Float,
        pressure: Float,
        normSpeed: Float,
        brushType: BrushType
    ): Float {
        val p = pressure.coerceIn(0.15f, 1.0f)
        return when (brushType) {
            BrushType.CALLIGRAPHY_BRUSH -> {
                val speedFactor = (1.18f - normSpeed * 0.24f).coerceIn(0.42f, 1.25f)
                val pressureFactor = 0.45f + p * 0.95f
                (baseWidth * 0.55f) * speedFactor * pressureFactor
            }
            BrushType.FOUNTAIN_PEN -> {
                val speedFactor = (1.05f - normSpeed * 0.12f).coerceIn(0.70f, 1.08f)
                (baseWidth * 0.42f) * speedFactor * (0.75f + p * 0.45f)
            }
            BrushType.PENCIL -> {
                (baseWidth * 0.36f) * (0.8f + p * 0.35f)
            }
            BrushType.HIGHLIGHTER -> baseWidth * 1.2f
        }
    }

    fun hitTestStroke(
        stroke: InkStroke,
        normX: Float,
        normY: Float,
        thresholdNorm: Float = 0.025f
    ): Boolean {
        for (pt in stroke.points) {
            if (hypot(pt.x - normX, pt.y - normY) <= thresholdNorm) {
                return true
            }
        }
        return false
    }
}
