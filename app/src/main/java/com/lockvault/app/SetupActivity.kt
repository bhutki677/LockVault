package com.lockvault.app

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import com.lockvault.app.databinding.ActivityLockStepBinding
import com.lockvault.app.lock.LockService
import com.lockvault.app.ui.PatternView
import com.lockvault.app.ui.PinKeypad
import com.lockvault.app.util.Prefs

/**
 * First-run onboarding: choose a lock type (PIN or pattern), then set and
 * confirm it. On success it persists the lock, marks setup as done, enables
 * the locker, and moves on to PermissionsActivity.
 */
class SetupActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLockStepBinding
    private var pinKeypad: PinKeypad? = null
    private var patternView: PatternView? = null

    private var chosenType: String = Prefs.LOCK_TYPE_PIN
    private var firstPin: String? = null
    private var firstPattern: List<Int>? = null

    private enum class Stage { CREATE, CONFIRM }
    private var stage = Stage.CREATE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Prefs.init(this)

        binding = ActivityLockStepBinding.inflate(layoutInflater)
        setContentView(binding.root)

        buildKeypad()
        buildPattern()
        chooseLockType()
    }

    private fun chooseLockType() {
        val types = arrayOf(
            getString(R.string.lock_type_pin),
            getString(R.string.lock_type_pattern)
        )
        AlertDialog.Builder(this)
            .setTitle(R.string.settings_title)
            .setItems(types) { _, which ->
                chosenType = if (which == 0) Prefs.LOCK_TYPE_PIN else Prefs.LOCK_TYPE_PATTERN
                if (which == 0) {
                    pinKeypad?.clear()
                    showPinStage(Stage.CREATE, create = true)
                } else {
                    patternView?.reset()
                    showPatternStage(Stage.CREATE)
                }
            }
            .setCancelable(false)
            .show()
    }

    // ---------- PIN keypad ----------
    private fun buildKeypad() {
        pinKeypad = PinKeypad(
            this,
            binding.keypadContainer,
            listOf(binding.pinDot0, binding.pinDot1, binding.pinDot2, binding.pinDot3)
        ).also {
            it.onComplete = { pin -> handlePinInput(pin) }
        }
    }

    // ---------- Pattern view ----------
    private fun buildPattern() {
        val size = resources.getDimensionPixelSize(R.dimen.pattern_view)
        patternView = PatternView(this).also { pv ->
            pv.onComplete = { seq -> handlePatternInput(seq) }
            binding.patternContainer.addView(
                pv,
                LinearLayout.LayoutParams(size, size)
            )
        }
    }

    private fun handlePinInput(pin: String) {
        when (stage) {
            Stage.CREATE -> {
                firstPin = pin
                showPinStage(Stage.CONFIRM, create = false)
            }
            Stage.CONFIRM -> {
                if (pin == firstPin) {
                    complete(Prefs.LOCK_TYPE_PIN, pin, null)
                } else {
                    binding.message.text = getString(R.string.pin_mismatch)
                    showPinStage(Stage.CONFIRM, create = false)
                }
            }
        }
    }

    private fun handlePatternInput(seq: List<Int>) {
        when (stage) {
            Stage.CREATE -> {
                if (seq.size < 4) {
                    binding.message.text = getString(R.string.pattern_min_points)
                    return
                }
                firstPattern = seq
                showPatternStage(Stage.CONFIRM)
            }
            Stage.CONFIRM -> {
                if (seq.size >= 4 && seq == firstPattern) {
                    complete(Prefs.LOCK_TYPE_PATTERN, null, seq)
                } else {
                    binding.message.text = getString(R.string.pattern_mismatch)
                    showPatternStage(Stage.CONFIRM)
                }
            }
        }
    }

    private fun showPinStage(next: Stage, create: Boolean) {
        stage = next
        binding.patternContainer.visibility = View.GONE
        binding.pinsRow.visibility = View.VISIBLE
        binding.keypadContainer.visibility = View.VISIBLE
        binding.titleText.text = getString(
            if (create) R.string.setup_title_pin else R.string.setup_confirm_pin
        )
        binding.message.text = ""
        pinKeypad?.clear()
    }

    private fun showPatternStage(next: Stage) {
        stage = next
        binding.keypadContainer.visibility = View.GONE
        binding.pinsRow.visibility = View.GONE
        binding.patternContainer.visibility = View.VISIBLE
        binding.titleText.text = getString(
            if (next == Stage.CREATE) R.string.setup_title_pattern
            else R.string.setup_confirm_pattern
        )
        if (next == Stage.CONFIRM) {
            binding.message.text = getString(R.string.pattern_confirm_prompt)
        } else {
            binding.message.text = ""
        }
    }

    private fun complete(type: String, pin: String?, pattern: List<Int>?) {
        Prefs.setLockType(type)
        if (type == Prefs.LOCK_TYPE_PIN && pin != null) {
            Prefs.savePin(pin)
        } else if (pattern != null) {
            Prefs.savePattern(pattern)
        }
        Prefs.setSetupDone(true)
        Prefs.setEnabled(true)
        startService(Intent(this, LockService::class.java))
        startActivity(Intent(this, PermissionsActivity::class.java))
        finish()
    }
}
