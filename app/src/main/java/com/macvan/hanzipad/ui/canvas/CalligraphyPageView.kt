package com.macvan.hanzipad.ui.canvas

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View
import com.macvan.hanzipad.model.BrushType
import com.macvan.hanzipad.model.EditorMode
import com.macvan.hanzipad.model.InkStroke
import com.macvan.hanzipad.model.PageDocument
import com.macvan.hanzipad.model.StrokePoint
import com.macvan.hanzipad.util.PageRenderer
import java.util.UUID
import kotlin.math.hypot

class CalligraphyPageView(context: Context) : View(context) {

    var page: PageDocument = PageDocument()
        set(value) {
            field = value
            invalidate()
        }

    var pageIndex: Int = 0
    var totalPages: Int = 1

    var editorMode: EditorMode = EditorMode.HANDWRITE
    var brushType: BrushType = BrushType.CALLIGRAPHY_BRUSH
    var brushColorArgb: Long = 0xFF1C1917
    var brushWidthRatio: Float = 0.014f
    var stylusOnlyMode: Boolean = false

    var onStrokeFinished: ((InkStroke) -> Unit)? = null
    var onStrokeErased: ((String) -> Unit)? = null
    var onCanvasTapInTypeMode: (() -> Unit)? = null

    private var activePoints: MutableList<StrokePoint>? = null
    private var activeStroke: InkStroke? = null
    private var eraserCursorX: Float = -1f
    private var eraserCursorY: Float = -1f

    private val eraserCursorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x88C62828.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }

    init {
        isFocusable = true
        isFocusableInTouchMode = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width <= 0 || height <= 0) return

        PageRenderer.renderPage(
            context = context,
            canvas = canvas,
            width = width.toFloat(),
            height = height.toFloat(),
            page = page,
            pageIndex = pageIndex,
            totalPages = totalPages,
            activeStroke = activeStroke
        )

        if (editorMode == EditorMode.ERASE && eraserCursorX >= 0f && eraserCursorY >= 0f) {
            canvas.drawCircle(eraserCursorX, eraserCursorY, width * 0.025f, eraserCursorPaint)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (width <= 0 || height <= 0) return false

        // In TYPE mode, allow parent scrolling unless user taps to focus text input
        if (editorMode == EditorMode.TYPE) {
            if (event.actionMasked == MotionEvent.ACTION_UP) {
                onCanvasTapInTypeMode?.invoke()
            }
            return true
        }

        // Palm rejection: if stylus-only mode is enabled, ignore finger touches
        val toolType = event.getToolType(0)
        if (stylusOnlyMode && toolType != MotionEvent.TOOL_TYPE_STYLUS && toolType != MotionEvent.TOOL_TYPE_ERASER) {
            return false
        }

        // Hardware stylus eraser button support
        val effectiveMode = if (toolType == MotionEvent.TOOL_TYPE_ERASER) EditorMode.ERASE else editorMode

        val normX = (event.x / width.toFloat()).coerceIn(0f, 1f)
        val normY = (event.y / height.toFloat()).coerceIn(0f, 1f)
        val rawPressure = if (toolType == MotionEvent.TOOL_TYPE_STYLUS) {
            event.pressure.coerceIn(0.08f, 1.0f)
        } else {
            0.55f
        }

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                parent?.requestDisallowInterceptTouchEvent(true)
                if (effectiveMode == EditorMode.ERASE) {
                    eraserCursorX = event.x
                    eraserCursorY = event.y
                    eraseAt(normX, normY)
                    invalidate()
                } else {
                    val pts = mutableListOf(StrokePoint(normX, normY, rawPressure))
                    activePoints = pts
                    activeStroke = InkStroke(
                        id = UUID.randomUUID().toString(),
                        points = pts,
                        colorArgb = brushColorArgb,
                        baseWidthRatio = brushWidthRatio,
                        brushType = brushType
                    )
                    invalidate()
                }
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (effectiveMode == EditorMode.ERASE) {
                    eraserCursorX = event.x
                    eraserCursorY = event.y
                    eraseAt(normX, normY)
                    invalidate()
                } else {
                    val pts = activePoints ?: return true
                    // Consume historical stylus samples for ultra-smooth 120Hz curves
                    for (h in 0 until event.historySize) {
                        val hx = (event.getHistoricalX(h) / width.toFloat()).coerceIn(0f, 1f)
                        val hy = (event.getHistoricalY(h) / height.toFloat()).coerceIn(0f, 1f)
                        val hp = if (toolType == MotionEvent.TOOL_TYPE_STYLUS) {
                            event.getHistoricalPressure(h).coerceIn(0.08f, 1.0f)
                        } else 0.55f
                        appendPointIfFarEnough(pts, hx, hy, hp)
                    }
                    appendPointIfFarEnough(pts, normX, normY, rawPressure)
                    invalidate()
                }
                return true
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
                if (effectiveMode == EditorMode.ERASE) {
                    eraserCursorX = -1f
                    eraserCursorY = -1f
                    invalidate()
                } else {
                    val finished = activeStroke?.let { stroke ->
                        stroke.copy(points = stroke.points.toList())
                    }
                    activePoints = null
                    activeStroke = null
                    invalidate()
                    if (finished != null && finished.points.isNotEmpty()) {
                        onStrokeFinished?.invoke(finished)
                    }
                }
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun appendPointIfFarEnough(
        pts: MutableList<StrokePoint>,
        nx: Float,
        ny: Float,
        pressure: Float
    ) {
        val last = pts.lastOrNull()
        if (last == null || hypot(nx - last.x, ny - last.y) >= 0.0022f) {
            pts.add(StrokePoint(nx, ny, pressure))
        }
    }

    private fun eraseAt(normX: Float, normY: Float) {
        val hit = page.strokes.lastOrNull { PageRenderer.hitTestStroke(it, normX, normY, 0.028f) }
        if (hit != null) {
            onStrokeErased?.invoke(hit.id)
        }
    }
}
