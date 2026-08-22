package com.lockvault.app.lock

import android.content.Context
import android.content.pm.ApplicationInfo
import android.graphics.PixelFormat
import android.os.Build
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import com.lockvault.app.R
import com.lockvault.app.databinding.OverlayLockBinding
import com.lockvault.app.ui.PatternView
import com.lockvault.app.ui.PinKeypad
import com.lockvault.app.util.Prefs

/**
 * Holds and manages the full-screen lock screen that appears over a protected
 * app. It renders either a PIN keypad or a pattern grid (whichever Prefs.lockType
 * says), verifies the entry, and calls [onUnlocked] when correct.
 */
class LockOverlay(
    private val context: Context,
    private val onUnlocked: (String) -> Unit
) {
    private val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val binding: OverlayLockBinding =
        OverlayLockBinding.inflate(LayoutInflater.from(context))
    private var shown = false
    private var currentPackage: String? = null
    private var pinKeypad: PinKeypad? = null
    private var patternView: PatternView? = null
    private var pinAttempts = 0

    fun show(pkg: String) {
        if (shown) return
        currentPackage = pkg
        pinAttempts = 0

        binding.overlayAppName.text = labelFor(pkg)
        binding.message.text = ""

        val type = Prefs.lockType()
        if (type == Prefs.LOCK_TYPE_PATTERN) {
            showPatternUi()
        } else {
            showPinUi()
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                    or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.screenOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

        try {
            wm.addView(binding.root, params)
            shown = true
        } catch (_: Exception) {
            shown = false
        }
    }

    fun hide() {
        if (!shown) return
        try {
            wm.removeView(binding.root)
        } catch (_: Exception) {
            // view already removed
        }
        shown = false
    }

    private fun showPinUi() {
        binding.patternContainer.visibility = View.GONE
        binding.pinsRow.visibility = View.VISIBLE
        binding.keypadContainer.visibility = View.VISIBLE
        binding.overlayHint.text = context.getString(R.string.unlock_enter_pin)

        if (pinKeypad == null) {
            pinKeypad = PinKeypad(
                context,
                binding.keypadContainer,
                listOf(binding.pinDot0, binding.pinDot1, binding.pinDot2, binding.pinDot3)
            ).also { it.onComplete = { pin -> onPin(pin) } }
        }
        pinKeypad?.clear()
    }

    private fun showPatternUi() {
        binding.keypadContainer.visibility = View.GONE
        binding.pinsRow.visibility = View.GONE
        binding.patternContainer.visibility = View.VISIBLE
        binding.overlayHint.text = context.getString(R.string.unlock_draw_pattern)

        if (patternView == null) {
            val size = context.resources.getDimensionPixelSize(R.dimen.pattern_view)
            patternView = PatternView(context).also { pv ->
                pv.onComplete = { seq -> onPattern(seq) }
                binding.patternContainer.addView(
                    pv,
                    WindowManager.LayoutParams(size, size)
                )
            }
        }
        patternView?.reset()
    }

    private fun onPin(pin: String) {
        if (Prefs.verifyPin(pin)) {
            unlocked()
        } else {
            pinAttempts++
            binding.message.text = context.getString(
                R.string.unlock_wrong, (5 - pinAttempts).coerceAtLeast(1)
            )
            pinKeypad?.clear()
        }
    }

    private fun onPattern(seq: List<Int>) {
        if (Prefs.verifyPattern(seq)) {
            unlocked()
        } else {
            binding.message.text = context.getString(R.string.pattern_mismatch)
            patternView?.reset()
        }
    }

    private fun unlocked() {
        val pkg = currentPackage ?: return
        hide()
        onUnlocked(pkg)
    }

    private fun labelFor(pkg: String): String {
        return try {
            val pm = context.packageManager
            val ai = pm.getApplicationInfo(pkg, 0)
            pm.getApplicationLabel(ai).toString()
        } catch (_: Exception) {
            pkg
        }
    }

    private fun overlayType(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }
    }
}
