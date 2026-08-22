package com.lockvault.app

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.lockvault.app.databinding.ActivityLockStepBinding
import com.lockvault.app.ui.PatternView
import com.lockvault.app.ui.PinKeypad
import com.lockvault.app.util.Prefs

/**
 * Change lock flow: verify the current lock (PIN or pattern per
 * Prefs.lockType), then let the user pick a new lock type and set + confirm a
 * fresh value. The new lock replaces the old one on success.
 */
class ChangeLockActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLockStepBinding
    private var pinKeypad: PinKeypad? = null
    private var patternView: PatternView? = null

    private var currentType: String = Prefs.LOCK_TYPE_PIN
    private var nextType: String = Prefs.LOCK_TYPE_PIN
    private var firstPin: String? = null
    private var firstPattern: List<Int>? = null

    private enum class Stage { VERIFY, CREATE, CONFIRM }
    private var stage = Stage.VERIFY

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Prefs.init(this)

        binding = ActivityLockStepBinding.inflate(layoutInflater)
        setContentView(binding.root)

        currentType = Prefs.lockType()
        nextType = currentType

        buildKeypad()
        buildPattern()
        startVerify()
    }

    private fun buildKeypad() {
        pinKeypad = PinKeypad(
            this,
            binding.keypadContainer,
            listOf(binding.pinDot0, binding.pinDot1, binding.pinDot2, binding.pinDot3)
        ).also { it.onComplete = { pin -> handlePinInput(pin) } }
    }

    private fun buildPattern() {
        val size = resources.getDimensionPixelSize(R.dimen.pattern_view)
        patternView = PatternView(this).also { pv ->
            pv.onComplete = { seq -> handlePatternInput(seq) }
            binding.patternContainer.addView(pv, LinearLayout.LayoutParams(size, size))
        }
    }

    // ---------- Verify current ----------
    private fun startVerify() {
        stage = Stage.VERIFY
        if (currentType == Prefs.LOCK_TYPE_PIN) {
            showPinUi()
            binding.titleText.text = getString(R.string.verify_title, getString(R.string.lock_type_pin))
        } else {
            showPatternUi()
            binding.titleText.text = getString(R.string.verify_title, getString(R.string.lock_type_pattern))
        }
        binding.message.text = ""
        pinKeypad?.clear()
        patternView?.reset()
    }

    private fun handlePinInput(pin: String) {
        when (stage) {
            Stage.VERIFY -> {
                if (Prefs.verifyPin(pin)) {
                    chooseNextType()
                } else {
                    binding.message.text = getString(R.string.verify_wrong, getString(R.string.lock_type_pin))
                    pinKeypad?.clear()
                }
            }
            Stage.CREATE -> {
                firstPin = pin
                stage = Stage.CONFIRM
                binding.titleText.text = getString(R.string.setup_confirm_pin)
                binding.message.text = ""
                pinKeypad?.clear()
            }
            Stage.CONFIRM -> {
                if (pin == firstPin) {
                    Prefs.savePin(pin)
                    Prefs.setLockType(Prefs.LOCK_TYPE_PIN)
                    done()
                } else {
                    binding.message.text = getString(R.string.pin_mismatch)
                    stage = Stage.CONFIRM
                    pinKeypad?.clear()
                }
            }
        }
    }

    private fun handlePatternInput(seq: List<Int>) {
        when (stage) {
            Stage.VERIFY -> {
                if (Prefs.verifyPattern(seq)) {
                    chooseNextType()
                } else {
                    binding.message.text = getString(R.string.verify_wrong, getString(R.string.lock_type_pattern))
                    patternView?.reset()
                }
            }
            Stage.CREATE -> {
                if (seq.size < 4) {
                    binding.message.text = getString(R.string.pattern_min_points)
                    return
                }
                firstPattern = seq
                stage = Stage.CONFIRM
                binding.titleText.text = getString(R.string.setup_confirm_pattern)
                binding.message.text = getString(R.string.pattern_confirm_prompt)
                patternView?.reset()
            }
            Stage.CONFIRM -> {
                if (seq.size >= 4 && seq == firstPattern) {
                    Prefs.savePattern(seq)
                    Prefs.setLockType(Prefs.LOCK_TYPE_PATTERN)
                    done()
                } else {
                    binding.message.text = getString(R.string.pattern_mismatch)
                    stage = Stage.CONFIRM
                    patternView?.reset()
                }
            }
        }
    }

    /** After verifying, let the user pick the new lock type. */
    private fun chooseNextType() {
        val types = arrayOf(
            getString(R.string.lock_type_pin),
            getString(R.string.lock_type_pattern)
        )
        AlertDialog.Builder(this)
            .setTitle(R.string.change_lock)
            .setItems(types) { _, which ->
                nextType = if (which == 0) Prefs.LOCK_TYPE_PIN else Prefs.LOCK_TYPE_PATTERN
                stage = Stage.CREATE
                if (nextType == Prefs.LOCK_TYPE_PIN) {
                    showPinUi()
                    binding.titleText.text = getString(R.string.setup_title_pin)
                    binding.message.text = ""
                    pinKeypad?.clear()
                } else {
                    showPatternUi()
                    binding.titleText.text = getString(R.string.setup_title_pattern)
                    binding.message.text = ""
                    patternView?.reset()
                }
            }
            .show()
    }

    private fun done() {
        Toast.makeText(this, R.string.changed_success, Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun showPinUi() {
        binding.patternContainer.visibility = View.GONE
        binding.pinsRow.visibility = View.VISIBLE
        binding.keypadContainer.visibility = View.VISIBLE
    }

    private fun showPatternUi() {
        binding.keypadContainer.visibility = View.GONE
        binding.pinsRow.visibility = View.GONE
        binding.patternContainer.visibility = View.VISIBLE
    }
}
