package com.lockvault.app.util

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Central persistence for LockVault.
 *
 * Security note: we never store the PIN or pattern in plain text. A per-user
 * random salt is generated on save and the value is stored as a salted
 * SHA-256 hash. Verifying compares the freshly-computed hash only.
 */
object Prefs {

    private const val PREFS = "lockvault_prefs"
    private const val PREFS_LOCKED = "lockvault_locked_apps"

    private const val KEY_SETUP = "is_setup"
    private const val KEY_ENABLED = "is_enabled"
    private const val KEY_LOCK_TYPE = "lock_type"          // "pin" | "pattern"
    private const val KEY_PIN_HASH = "pin_hash"
    private const val KEY_PIN_SALT = "pin_salt"
    private const val KEY_PATTERN_HASH = "pattern_hash"
    private const val KEY_PATTERN_SALT = "pattern_salt"
    private const val KEY_AUTOLOCK = "autolock_delay"      // seconds (0 = immediate)
    private const val KEY_IS_PRO = "is_pro"
    private const val KEY_PREMIUM_THEME = "premium_theme"

    const val LOCK_TYPE_PIN = "pin"
    const val LOCK_TYPE_PATTERN = "pattern"

    /** Number of apps a Free user may protect. Pro unlocks unlimited. */
    const val FREE_LOCK_LIMIT = 5

    private lateinit var prefs: SharedPreferences
    private lateinit var lockedPrefs: SharedPreferences

    fun init(context: Context) {
        if (!::prefs.isInitialized) {
            val app = context.applicationContext
            prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            lockedPrefs = app.getSharedPreferences(PREFS_LOCKED, Context.MODE_PRIVATE)
        }
    }

    // ---- Setup / enabled ------------------------------------------------
    fun isSetup(): Boolean = prefs.getBoolean(KEY_SETUP, false)

    fun setSetupDone(done: Boolean) {
        prefs.edit().putBoolean(KEY_SETUP, done).apply()
    }

    fun isEnabled(): Boolean = prefs.getBoolean(KEY_ENABLED, false)

    fun setEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    // ---- Lock type ------------------------------------------------------
    fun lockType(): String = prefs.getString(KEY_LOCK_TYPE, LOCK_TYPE_PIN) ?: LOCK_TYPE_PIN

    fun setLockType(type: String) {
        prefs.edit().putString(KEY_LOCK_TYPE, if (type == LOCK_TYPE_PATTERN) LOCK_TYPE_PATTERN else LOCK_TYPE_PIN).apply()
    }

    // ---- PIN (salted hash) ----------------------------------------------
    fun savePin(pin: String) {
        val salt = randomSalt()
        prefs.edit()
            .putString(KEY_PIN_SALT, salt)
            .putString(KEY_PIN_HASH, sha256(salt + pin))
            .apply()
    }

    fun hasPin(): Boolean = !prefs.getString(KEY_PIN_HASH, null).isNullOrEmpty()

    fun verifyPin(pin: String): Boolean {
        val salt = prefs.getString(KEY_PIN_SALT, null) ?: return false
        val hash = prefs.getString(KEY_PIN_HASH, null) ?: return false
        return hash == sha256(salt + pin)
    }

    // ---- Pattern (salted hash over comma-joined node indexes) -----------
    fun savePattern(pattern: List<Int>) {
        val salt = randomSalt()
        val value = pattern.joinToString(",")
        prefs.edit()
            .putString(KEY_PATTERN_SALT, salt)
            .putString(KEY_PATTERN_HASH, sha256(salt + value))
            .apply()
    }

    fun hasPattern(): Boolean = !prefs.getString(KEY_PATTERN_HASH, null).isNullOrEmpty()

    fun verifyPattern(pattern: List<Int>): Boolean {
        val salt = prefs.getString(KEY_PATTERN_SALT, null) ?: return false
        val hash = prefs.getString(KEY_PATTERN_HASH, null) ?: return false
        return hash == sha256(salt + pattern.joinToString(","))
    }

    // ---- Auto-lock delay (seconds) --------------------------------------
    fun autolockDelay(): Int = prefs.getInt(KEY_AUTOLOCK, 0)

    fun setAutolockDelay(seconds: Int) {
        prefs.edit().putInt(KEY_AUTOLOCK, seconds.coerceAtLeast(0)).apply()
    }

    // ---- Free / Pro (freemium) ------------------------------------------
    /**
     * Whether the user owns LockVault Pro. Defaults to false (Free).
     * Persisted so it survives app restarts. Currently only set (as a
     * simulation) by [com.lockvault.app.billing.BillingManager]; real Play
     * Billing will drive this once owner credentials exist.
     */
    fun isPro(): Boolean = prefs.getBoolean(KEY_IS_PRO, false)

    fun setPro(pro: Boolean) {
        prefs.edit().putBoolean(KEY_IS_PRO, pro).apply()
    }

    /** How many apps a Free user may lock. Pro is unlimited. */
    fun freeLockLimit(): Int = FREE_LOCK_LIMIT

    /**
     * True if the user may lock one more app given how many are currently
     * locked (Pro = always allowed; Free = must stay under the limit).
     */
    fun canLockMoreApps(currentLockedCount: Int): Boolean =
        isPro() || currentLockedCount < freeLockLimit()

    /**
     * Premium themes are a Pro feature. Theme selection/actual theming is not
     * wired up yet — this flag exists so gating code can query it. Returns
     * isPro() for now; a real theme picker would consult a stored choice and
     * only expose the premium set to Pro users.
     */
    fun isPremiumThemesEnabled(): Boolean = isPro()

    // ---- Locked apps -----------------------------------------------------
    fun getLockedApps(): MutableSet<String> =
        HashSet(lockedPrefs.getStringSet(KEY_LOCKED_APPS_SHARED, emptySet()) ?: emptySet())

    fun setLockedApps(packages: Set<String>) {
        lockedPrefs.edit().putStringSet(KEY_LOCKED_APPS_SHARED, packages).apply()
    }

    private const val KEY_LOCKED_APPS_SHARED = "locked_apps"

    // ---- Reset -----------------------------------------------------------
    fun reset() {
        prefs.edit().clear().apply()
        lockedPrefs.edit().clear().apply()
    }

    // ---- Hashing helpers --------------------------------------------------
    private fun randomSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }

    fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }
}
