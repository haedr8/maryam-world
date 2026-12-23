package com.maryamworld.app.data

import android.content.Context
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Small settings stored only on this device. The PIN is stored as a salted hash, never as text. */
class Settings(context: Context) {
    private val p = context.applicationContext.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    var setupDone: Boolean
        get() = p.getBoolean("setup_done", false)
        set(v) { p.edit().putBoolean("setup_done", v).apply() }

    var currentChildId: Long
        get() = p.getLong("current_child", -1L)
        set(v) { p.edit().putLong("current_child", v).apply() }

    /** Minutes per day, 0 = no limit, [Wellbeing.AUTO] = by the child's age (the default). */
    var dailyLimitMinutes: Int
        get() = p.getInt("daily_limit", Wellbeing.AUTO)
        set(v) { p.edit().putInt("daily_limit", v).apply() }

    /** A short movement break every 10–15 minutes of play. */
    var breaksOn: Boolean
        get() = p.getBoolean("breaks", true)
        set(v) { p.edit().putBoolean("breaks", v).apply() }

    /** Seconds between breaks when set (tests use a few seconds); 0 = by the child's age. */
    var breakEveryOverride: Int
        get() = p.getInt("break_every", 0)
        set(v) { p.edit().putInt("break_every", v).apply() }

    /** How many breaks so far (each break shows the next idea). */
    var breakCount: Int
        get() = p.getInt("break_count", 0)
        set(v) { p.edit().putInt("break_count", v).apply() }

    var soundOn: Boolean
        get() = p.getBoolean("sound", true)
        set(v) { p.edit().putBoolean("sound", v).apply() }

    var musicOn: Boolean
        get() = p.getBoolean("music", true)
        set(v) { p.edit().putBoolean("music", v).apply() }

    /** Parent override: open every area without collecting stars. */
    var unlockAll: Boolean
        get() = p.getBoolean("unlock_all", false)
        set(v) { p.edit().putBoolean("unlock_all", v).apply() }

    /** Bedtime stories stop automatically after this many minutes (0 = never). */
    var storyMinutes: Int
        get() = p.getInt("story_minutes", 15)
        set(v) { p.edit().putInt("story_minutes", v).apply() }

    // ----- kindergarten (chosen by the parent, for each child) -----
    /** Who brings the child: an id of Kinder.escorts. */
    fun kinderEscort(childId: Long): String = p.getString("kg_escort_$childId", "both") ?: "both"
    fun setKinderEscort(childId: Long, id: String) { p.edit().putString("kg_escort_$childId", id).apply() }
    /** First day as "yyyy-MM-dd", or null when it is not chosen. */
    fun kinderStart(childId: Long): String? = p.getString("kg_start_$childId", null)
    fun setKinderStart(childId: Long, day: String?) { p.edit().putString("kg_start_$childId", day).apply() }

    fun setPin(pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }.toHex()
        p.edit().putString("pin_salt", salt).putString("pin_hash", pbkdf2(salt, pin)).putString("pin_algo", "pbkdf2").apply()
    }

    /**
     * PINs made by older versions used one round of SHA-256; they still work once and are
     * then stored again with PBKDF2 (slow to guess even if the phone's files were copied).
     */
    fun checkPin(pin: String): Boolean {
        val salt = p.getString("pin_salt", null) ?: return false
        val stored = p.getString("pin_hash", null) ?: return false
        if (p.getString("pin_algo", null) == "pbkdf2") return pbkdf2(salt, pin) == stored
        val ok = hash(salt, pin) == stored
        if (ok) setPin(pin)
        return ok
    }

    // ----- PIN lockout: kept on disk, so closing the app does not reset it -----
    var pinFails: Int
        get() = p.getInt("pin_fails", 0)
        set(v) { p.edit().putInt("pin_fails", v).apply() }
    var pinLockedUntil: Long
        get() = p.getLong("pin_locked_until", 0L)
        set(v) { p.edit().putLong("pin_locked_until", v).apply() }
    /** How many times the pad has locked in a row: each lock lasts longer (30 s, 1, 2, 4… up to 15 min). */
    var pinLocks: Int
        get() = p.getInt("pin_locks", 0)
        set(v) { p.edit().putInt("pin_locks", v).apply() }

    /** Seconds this child has used the app today (resets every day). Each child has their own time. */
    fun usedSecondsToday(childId: Long): Int =
        if (p.getString("used_day_$childId", "") == today()) p.getInt("used_seconds_$childId", 0) else 0

    fun addUsedSeconds(childId: Long, n: Int) {
        val t = today()
        val now = usedSecondsToday(childId)
        p.edit().putString("used_day_$childId", t).putInt("used_seconds_$childId", now + n).apply()
    }

    fun resetUsageToday(childId: Long) { p.edit().putInt("used_seconds_$childId", 0).putString("used_day_$childId", today()).apply() }

    private fun today() = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun pbkdf2(salt: String, pin: String): String =
        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1") // available on Android 6
            .generateSecret(PBEKeySpec(pin.toCharArray(), salt.toByteArray(), 20_000, 256)).encoded.toHex()

    private fun hash(salt: String, pin: String): String =
        MessageDigest.getInstance("SHA-256").digest((salt + pin).toByteArray()).toHex()

    private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }

    companion object { const val NAME = "settings" }
}
