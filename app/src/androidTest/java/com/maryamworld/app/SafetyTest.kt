package com.maryamworld.app

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.maryamworld.app.data.AppDatabase
import com.maryamworld.app.data.Settings
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.security.MessageDigest

/** Parent PIN, per-child play time, and the database upgrade that must keep every child's progress. */
@RunWith(AndroidJUnit4::class)
class SafetyTest {
    private val ctx: Context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun pinWorksAndOldPinsAreUpgraded() {
        val prefs = ctx.getSharedPreferences(Settings.NAME, Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        val s = Settings(ctx)
        s.setPin("4821")
        assertTrue(s.checkPin("4821")); assertFalse(s.checkPin("4820"))
        // a PIN saved by version 0.1 (one round of SHA-256) still opens, and is then stored with PBKDF2
        val salt = "00112233445566778899aabbccddeeff"
        val old = MessageDigest.getInstance("SHA-256").digest((salt + "1357").toByteArray()).joinToString("") { "%02x".format(it) }
        prefs.edit().putString("pin_salt", salt).putString("pin_hash", old).remove("pin_algo").commit()
        assertTrue(s.checkPin("1357"))
        assertEquals("pbkdf2", prefs.getString("pin_algo", null))
        assertTrue(s.checkPin("1357")); assertFalse(s.checkPin("1358"))
        prefs.edit().clear().commit()
    }

    @Test fun playTimeIsPerChild() {
        ctx.getSharedPreferences(Settings.NAME, Context.MODE_PRIVATE).edit().clear().commit()
        val s = Settings(ctx)
        s.addUsedSeconds(1, 120)
        assertEquals(120, s.usedSecondsToday(1)); assertEquals(0, s.usedSecondsToday(2))
        s.resetUsageToday(1)
        assertEquals(0, s.usedSecondsToday(1))
    }

    /** A phone with version 1 of the database (no day_stats) upgrades without losing children or progress. */
    @Test fun databaseUpgradeKeepsProgress() = runBlocking {
        val name = "upgrade-test.db"
        ctx.deleteDatabase(name)
        ctx.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { db ->
            db.execSQL("CREATE TABLE IF NOT EXISTS `children` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `gender` TEXT NOT NULL, `ageGroup` TEXT NOT NULL, `stars` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL)")
            db.execSQL("CREATE TABLE IF NOT EXISTS `progress` (`childId` INTEGER NOT NULL, `skill` TEXT NOT NULL, `seen` INTEGER NOT NULL, `correct` INTEGER NOT NULL, `wrong` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`childId`, `skill`))")
            db.execSQL("INSERT INTO children (id, name, gender, ageGroup, stars, createdAt) VALUES (1, 'مريم', 'GIRL', 'A4_5', 12, 0)")
            db.execSQL("INSERT INTO progress VALUES (1, 'ar:ب', 3, 3, 0, 0)")
            db.version = 1
        }
        val room = Room.databaseBuilder(ctx, AppDatabase::class.java, name).addMigrations(AppDatabase.MIGRATION_1_2).build()
        try {
            assertEquals(1, room.children().count())
            assertEquals(3, room.progress().get(1, "ar:ب")?.correct)
            assertEquals(null, room.progress().getDay(1, "2026-01-01")) // the new table exists and works
        } finally { room.close(); ctx.deleteDatabase(name) }
    }
}
