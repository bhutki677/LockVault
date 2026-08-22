package com.lockvault.app.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import com.lockvault.app.R
import kotlin.math.hypot
import kotlin.math.min

/**
 * A custom 3x3 Android-lock pattern view.
 *
 * Draws the 9 nodes, records the touched node sequence on [ADVANCE_while a
 * finger drags], draws connecting lines, and exposes the resulting sequence
 * ([getSequence]) plus a reset. It serves both setup (draw + confirm) and
 * unlock. The caller decides whether a completed sequence is valid.
 */
class PatternView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : View(context, attrs, defStyle) {

    private data class PointF(val x: Float, val y: Float)

    /** Sequence of node indexes (0..8) drawn this stroke. Read via [getSequence]. */
    private val sequence = mutableListOf<Int>()

    /** Invoked once when the user lifts their finger after drawing >=1 node. */
    var onComplete: ((List<Int>) -> Unit)? = null

    /** Whether to clear the drawn stroke automatically after [onComplete] fires. */
    var clearOnComplete: Boolean = true

    private val nodes: Array<PointF?> = arrayOfNulls(9)

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG)

    private var nodeColor = Color.TRANSPARENT
    private var lineColor = Color.TRANSPARENT
    private var fingerX = 0f
    private var fingerY = 0f
    private var tracking = false

    init {
        nodeColor = ContextCompat.getColor(context, R.color.text_faint)
        lineColor = ContextCompat.getColor(context, R.color.accent_2)

        fillPaint.color = lineColor

        ringPaint.style = Paint.Style.STROKE
        ringPaint.strokeWidth = dp(2.5f)

        linePaint.color = lineColor
        linePaint.style = Paint.Style.STROKE
        linePaint.strokeWidth = dp(5f)
        linePaint.strokeCap = Paint.Cap.ROUND
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val pad = min(w, h) * 0.16f
        val cell = (min(w, h) - pad * 2f) / 2f
        for (i in 0 until 9) {
            val row = i / 3
            val col = i % 3
            nodes[i] = PointF(pad + col * cell, pad + row * cell)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // connecting lines
        for (i in 1 until sequence.size) {
            val a = nodes[sequence[i - 1]] ?: continue
            val b = nodes[sequence[i]] ?: continue
            canvas.drawLine(a.x, a.y, b.x, b.y, linePaint)
        }
        // line toward the current finger position
        if (tracking && sequence.isNotEmpty()) {
            val a = nodes[sequence.last()] ?: return
            canvas.drawLine(a.x, a.y, fingerX, fingerY, linePaint)
        }

        // nodes
        val radius = dp(16f)
        for (i in 0 until 9) {
            val p = nodes[i] ?: continue
            val selected = sequence.contains(i)
            ringPaint.strokeWidth = dp(2.5f)
            ringPaint.color = if (selected) lineColor else nodeColor
            canvas.drawCircle(p.x, p.y, radius, ringPaint)
            if (selected) {
                canvas.drawCircle(p.x, p.y, radius, fillPaint)
                canvas.drawCircle(p.x, p.y, dp(6f), fillPaint)
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                startStroke(event.x, event.y)
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                if (tracking) {
                    fingerX = event.x
                    fingerY = event.y
                    addNodeAt(event.x, event.y)
                    invalidate()
                }
                return true
            }
            MotionEvent.ACTION_UP -> {
                if (tracking) {
                    tracking = false
                    invalidate()
                    if (sequence.isNotEmpty()) {
                        val drawn = sequence.toList()
                        onComplete?.invoke(drawn)
                        if (clearOnComplete) reset()
                    }
                }
                return true
            }
            MotionEvent.ACTION_CANCEL -> {
                tracking = false
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun startStroke(x: Float, y: Float) {
        sequence.clear()
        tracking = true
        fingerX = x
        fingerY = y
        addNodeAt(x, y)
        invalidate()
    }

    private fun addNodeAt(x: Float, y: Float) {
        val reach = dp(38f)
        var best = -1
        var bestDist = Float.MAX_VALUE
        for (i in 0 until 9) {
            val p = nodes[i] ?: continue
            val d = hypot(p.x - x, p.y - y)
            if (d < reach && d < bestDist) {
                bestDist = d
                best = i
            }
        }
        if (best >= 0) {
            if (sequence.contains(best)) return
            sequence.add(best)
            val p = nodes[best]
            if (p != null) {
                fingerX = p.x
                fingerY = p.y
            }
        }
    }

    fun getSequence(): List<Int> = sequence.toList()

    fun reset() {
        sequence.clear()
        tracking = false
        invalidate()
    }

    private fun dp(v: Float): Float = v * resources.displayMetrics.density
}
