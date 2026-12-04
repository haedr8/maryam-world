package com.maryamworld.app

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.maryamworld.app.data.AppDatabase
import com.maryamworld.app.data.Settings
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/**
 * Walks through the whole app like a parent and a child would, on every emulator in CI,
 * and saves a screenshot of each screen so they can be reviewed.
 */
@RunWith(AndroidJUnit4::class)
class AppFlowTest {
    @get:Rule val compose = createEmptyComposeRule()

    /** On any failure, save a screenshot of what was on screen. */
    @get:Rule val onFail = object : org.junit.rules.TestWatcher() {
        override fun failed(e: Throwable?, d: org.junit.runner.Description?) { runCatching { shot("zz_failure") } }
    }

    private val ctx: Context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Before fun freshInstall() {
        AppDatabase.get(ctx).clearAllTables() // the database stays open between tests, so empty it
        ctx.getSharedPreferences(Settings.NAME, Context.MODE_PRIVATE).edit().clear().commit()
        Settings(ctx).dailyLimitMinutes = 0  // these tests walk through the app: no time limit, no breaks
        Settings(ctx).breaksOn = false
    }

    private fun shot(name: String) {
        runCatching { compose.waitForIdle() }
        Thread.sleep(700) // let animations settle
        val bmp: Bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot() ?: return
        val dir = File(ctx.getExternalFilesDir(null), "shots").apply { mkdirs() }
        FileOutputStream(File(dir, "$name.png")).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun waitTag(tag: String) = compose.waitUntil(8_000) {
        compose.onAllNodes(androidx.compose.ui.test.hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()
    }

    private fun pin(code: String) = code.forEach { compose.onNodeWithTag("pad_$it").performClick() }

    @Test fun fullFlow() {
        ActivityScenario.launch(MainActivity::class.java).use {
            // 1. First launch: parent setup
            waitTag("setup_name")
            shot("01_setup")
            compose.onNodeWithTag("setup_start").performScrollTo().performClick()
            compose.onNodeWithTag("setup_error").assertIsDisplayed() // empty PIN must be refused
            compose.onNodeWithTag("setup_name").performTextReplacement("مريم")
            compose.onNodeWithTag("setup_girl").performClick()
            compose.onNodeWithTag("setup_pin").performScrollTo().performTextInput("1234")
            compose.onNodeWithTag("setup_pin2").performScrollTo().performTextInput("1234")
            compose.onNodeWithTag("setup_start").performScrollTo().performClick()

            // 2. World map greets Maryam by name
            waitTag("map")
            compose.onNodeWithText("أهلاً مريم", substring = true).assertIsDisplayed()
            shot("02_map")

            // 3. Animals: open the book, an item, then a quiz with one wrong and one right answer
            compose.onNodeWithTag("map").performScrollToNode(androidx.compose.ui.test.hasTestTag("zone_animals")); compose.onNodeWithTag("zone_animals").performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
            waitTag("zone_home")
            shot("03_zone")
            compose.onNodeWithTag("act_book").performClick()
            waitTag("book_animals")
            compose.onNodeWithTag("item_0").performClick()
            waitTag("item_screen")
            compose.onNodeWithTag("item_en").assertIsDisplayed()
            shot("03b_item")
            compose.onNodeWithTag("next").performScrollTo().performClick()
            compose.onNodeWithTag("back").performClick(); waitTag("book_animals")
            compose.onNodeWithTag("back").performClick(); waitTag("zone_home")
            compose.onNodeWithTag("act_WHERE_ANIMAL").performClick()
            waitTag("quiz_screen")
            compose.onAllNodes(androidx.compose.ui.test.hasTestTag("opt_no"))[0].performScrollTo().performClick()
            compose.waitUntil(4_000) { compose.onAllNodes(androidx.compose.ui.test.hasContentDescription("مريم حزينة قليلاً")).fetchSemanticsNodes().isNotEmpty() }
            shot("03c_quiz_wrong")
            compose.waitUntil(5_000) { compose.onAllNodes(androidx.compose.ui.test.hasContentDescription("مريم تفكّر")).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithTag("opt_ok").performScrollTo().performClick()
            compose.waitUntil(4_000) { compose.onAllNodes(androidx.compose.ui.test.hasContentDescription("مريم فرحانة")).fetchSemanticsNodes().isNotEmpty() }
            shot("03d_quiz_right")
            compose.onNodeWithTag("back").performClick(); waitTag("zone_home")
            compose.onNodeWithTag("back").performClick(); waitTag("map")

            // 4. Parent gate: wrong PIN refused, right PIN accepted
            compose.onNodeWithTag("parent_lock").performClick()
            waitTag("pin_screen")
            pin("9999")
            compose.onNodeWithTag("pin_error").assertIsDisplayed()
            shot("04_pin_wrong")
            pin("1234")
            waitTag("parent_screen")
            shot("05_parent")

            // 5. Add a second child, rename him, save
            compose.onNodeWithTag("add_child").performClick()
            // wait until the editor really shows the new child before typing
            compose.waitUntil(8_000) { compose.onAllNodes(androidx.compose.ui.test.hasText("ملف طفل 2", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            compose.onNodeWithTag("child_name").performScrollTo().performTextReplacement("علي")
            compose.onNodeWithTag("child_name").assert(androidx.compose.ui.test.hasText("علي"))
            compose.onNodeWithTag("child_name").performImeAction() // the keyboard's "Done" key closes it
            compose.waitForIdle(); Thread.sleep(800)
            compose.onNodeWithTag("save_child").performScrollTo().performClick()
            compose.waitUntil(8_000) { compose.onAllNodes(androidx.compose.ui.test.hasText("ملف علي", substring = true)).fetchSemanticsNodes().isNotEmpty() }
            shot("06_parent_two_kids")

            // 6. Choose child screen, pick the boy: Maryam must speak to a boy
            compose.onNodeWithTag("to_kids").performScrollTo().performClick()
            waitTag("kids_grid")
            shot("07_kids")
            compose.onNodeWithText("علي").performClick()
            waitTag("map")
            compose.onNodeWithText("أنتَ مستعد", substring = true).assertIsDisplayed()
            shot("08_map_boy")

            // 7. Daily limit: set 0 → no rest screen; then the back button returns to the map
            compose.onNodeWithTag("parent_lock").performClick()
            waitTag("pin_screen")
            pin("1234")
            waitTag("parent_screen")
            compose.onNodeWithTag("limit_10").performScrollTo().performClick()
            compose.onNodeWithTag("to_child").performScrollTo().performClick()
            waitTag("map")
        }
    }
}
