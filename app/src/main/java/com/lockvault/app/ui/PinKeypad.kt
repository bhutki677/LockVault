package com.lockvault.app.ui

import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.lockvault.app.R

/**
 * Builds the on-screen 3x4 PIN keypad into a LinearLayout and keeps a row of
 * "dots" in sync with the number of digits entered.
 *
 * It is intentionally dumb: it only collects up to [length] digits and, once
 * the PIN reaches full length, invokes [onComplete] with the digits entered.
 * Verification / stage logic lives in the caller.
 */
class PinKeypad(
    private val context: Context,
    private val container: LinearLayout,
    private val dots: List<ImageView>,
    private val length: Int = 4
) {
    private val buffer = StringBuilder()

    /** Called with the full PIN once [length] digits have been entered. */
    var onComplete: ((String) -> Unit)? = null

    init {
        buildKeypad()
    }

    private fun buildKeypad() {
        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("DEL", "0", "")
        )
        for (row in rows) {
            val rowLayout = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            for (label in row) {
                rowLayout.addView(createKey(label))
            }
            container.addView(rowLayout)
        }
    }

    private fun createKey(label: String): TextView {
        val size = context.resources.getDimensionPixelSize(R.dimen.key_pad_size)
        val margins = dp(8)
        val tv = TextView(context)
        val lp = LinearLayout.LayoutParams(size, size).apply {
            setMargins(margins, 0, margins, 0)
        }
        tv.layoutParams = lp
        tv.gravity = Gravity.CENTER
        tv.textSize = 26f
        tv.setTextColor(ContextCompat.getColor(context, R.color.text))
        tv.background = ContextCompat.getDrawable(context, R.drawable.bg_key)
        tv.isClickable = true

        if (label.isEmpty()) {
            tv.visibility = View.INVISIBLE
        } else {
            tv.text = if (label == "DEL") "\u232B" else label
        }

        tv.setOnClickListener {
            when (label) {
                "DEL" -> backspace()
                "" -> Unit
                else -> append(label)
            }
        }
        return tv
    }

    private fun append(digit: String) {
        if (buffer.length >= length) return
        buffer.append(digit)
        updateDots()
        if (buffer.length == length) {
            // restart next time a stage wants a fresh PIN
            val entered = buffer.toString()
            clear()
            onComplete?.invoke(entered)
        }
    }

    private fun backspace() {
        if (buffer.isNotEmpty()) {
            buffer.deleteCharAt(buffer.length - 1)
            updateDots()
        }
    }

    private fun updateDots() {
        for (i in dots.indices) {
            val res = if (i < buffer.length) R.drawable.pin_dot_filled else R.drawable.pin_dot_empty
            dots[i].setBackgroundResource(res)
        }
    }

    /** Reset the entered PIN and empty the dots. */
    fun clear() {
        buffer.clear()
        updateDots()
    }

    private fun dp(v: Int): Int = (v * context.resources.displayMetrics.density).toInt()
}
