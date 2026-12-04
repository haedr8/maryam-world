package com.maryamworld.app

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.maryamworld.app.ui.components.MaryamSays
import com.maryamworld.app.ui.maryam.MaryamController
import com.maryamworld.app.ui.maryam.MaryamEvent
import com.maryamworld.app.ui.maryam.MaryamMood
import com.maryamworld.app.ui.maryam.rememberMaryam
import com.maryamworld.app.ui.theme.C
import com.maryamworld.app.ui.theme.MaryamTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/** Every event must show its own expression, one at a time, and reactions must end. */
@RunWith(AndroidJUnit4::class)
class MaryamMoodsTest {
    @get:Rule val compose = createComposeRule()
    private lateinit var maryam: MaryamController

    private fun shot(name: String) {
        runCatching { compose.waitForIdle() }
        Thread.sleep(600)
        val bmp: Bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot() ?: return
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val dir = File(ctx.getExternalFilesDir(null), "shots").apply { mkdirs() }
        FileOutputStream(File(dir, "$name.png")).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun showsOnly(mood: MaryamMood) {
        compose.waitUntil(5_000) {
            compose.onAllNodes(hasTestTag("maryam_img")).fetchSemanticsNodes().size == 1 &&
                compose.onAllNodes(hasContentDescription(mood.label)).fetchSemanticsNodes().size == 1
        }
    }

    @Test fun everyEventHasItsExpression() {
        compose.setContent {
            MaryamTheme {
                maryam = rememberMaryam(MaryamEvent.Explaining)
                Box(Modifier.fillMaxSize().background(C.Cream).padding(16.dp)) {
                    MaryamSays("اختبار تعابير مريم: ${maryam.mood.label}", maryam.mood)
                }
            }
        }
        showsOnly(MaryamMood.EXPLAIN)

        // Persistent faces (stay until the screen changes them)
        listOf(MaryamEvent.AppOpened, MaryamEvent.Question, MaryamEvent.Bedtime, MaryamEvent.StoryEnd).forEach { e ->
            compose.runOnIdle { maryam.react(e) }
            showsOnly(e.mood)
            shot("m_${e.name}")
        }

        // Short reactions: show, then go back to the screen's calm face
        compose.runOnIdle { maryam.setBase(MaryamEvent.Explaining) }
        listOf(MaryamEvent.Correct, MaryamEvent.LessonComplete, MaryamEvent.Discovery, MaryamEvent.Achievement, MaryamEvent.BigReward).forEach { e ->
            compose.runOnIdle { maryam.react(e) }
            showsOnly(e.mood)
            shot("m_${e.name}")
            // newer Compose test clocks do not run timers by themselves: move time on, like a few seconds passing
            compose.mainClock.advanceTimeBy(8_000)
            showsOnly(MaryamMood.EXPLAIN) // returns by itself
        }

        // Wrong answer: a short, gentle sad face, then "let's think again" – never stays sad.
        compose.runOnIdle { maryam.react(MaryamEvent.Wrong) }
        showsOnly(MaryamMood.SAD)
        shot("m_Wrong")
        compose.mainClock.advanceTimeBy(8_000)
        showsOnly(MaryamMood.THINKING)
        shot("m_Wrong_after")
        compose.runOnIdle { assertEquals(MaryamMood.THINKING, maryam.mood) }
    }
}
