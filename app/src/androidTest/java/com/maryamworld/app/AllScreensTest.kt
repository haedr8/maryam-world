package com.maryamworld.app

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.click
import androidx.compose.ui.test.swipe
import androidx.compose.ui.geometry.Offset
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.maryamworld.app.content.Content
import com.maryamworld.app.data.AppDatabase
import com.maryamworld.app.data.Child
import com.maryamworld.app.data.Settings
import com.maryamworld.app.ui.screens.activitiesFor
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.FileOutputStream

/** Opens every area and every lesson/game in it, to be sure nothing crashes on any device. */
@RunWith(AndroidJUnit4::class)
class AllScreensTest {
    @get:Rule val compose = createEmptyComposeRule()
    @get:Rule val onFail = object : org.junit.rules.TestWatcher() {
        override fun failed(e: Throwable?, d: org.junit.runner.Description?) { runCatching { shot("zz_all_failure") } }
    }
    private val ctx: Context get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Before fun fresh() {
        AppDatabase.get(ctx).clearAllTables() // the database stays open between tests, so empty it
        ctx.getSharedPreferences(Settings.NAME, Context.MODE_PRIVATE).edit().clear().commit()
        Settings(ctx).dailyLimitMinutes = 0  // these tests walk through the app: no time limit, no breaks
        Settings(ctx).breaksOn = false
        Settings(ctx).unlockAll = true      // open every area and level
        Settings(ctx).soundOn = false       // quiet and fast
    }

    private fun shot(name: String) {
        runCatching { compose.waitForIdle() }
        Thread.sleep(500)
        val bmp: Bitmap = InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot() ?: return
        val dir = File(ctx.getExternalFilesDir(null), "shots").apply { mkdirs() }
        FileOutputStream(File(dir, "$name.png")).use { bmp.compress(Bitmap.CompressFormat.PNG, 90, it) }
        runCatching { audit(name, dir) }
    }

    /**
     * Child-friendly check of every button on the screen: big enough for a small finger
     * (48dp, Android's own advice) and with a name a screen reader can say. Problems are
     * written to shots/a11y.txt; the CI summary counts them.
     */
    private fun audit(screen: String, dir: File) {
        val d = ctx.resources.displayMetrics.density
        val lines = mutableListOf<String>()
        compose.onAllNodes(androidx.compose.ui.test.hasClickAction()).fetchSemanticsNodes().forEach { n ->
            val c = n.config
            val tag = c.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag) ?: "?"
            val text = c.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Text)?.joinToString(" ") { it.text }.orEmpty()
            val desc = c.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.ContentDescription)?.joinToString(" ").orEmpty()
            val label = c.getOrNull(androidx.compose.ui.semantics.SemanticsActions.OnClick)?.label.orEmpty()
            // a switch draws small but Android already gives it a 48dp touch area
            if (c.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.Role) == androidx.compose.ui.semantics.Role.Switch) return@forEach
            // the button's real size (a button half-hidden at the screen edge is not "small")
            val w = n.size.width / d; val h = n.size.height / d
            if (n.size.width > 0 && n.size.height > 0 && (w < 47.5f || h < 47.5f)) lines += "$screen\tsmall\t$tag\t${w.toInt()}x${h.toInt()}dp\t${(text + desc).take(30)}"
            if (text.isBlank() && desc.isBlank() && label.isBlank()) lines += "$screen\tnoname\t$tag"
        }
        if (lines.isNotEmpty()) File(dir, "a11y.txt").appendText(lines.joinToString("\n", postfix = "\n"))
    }

    private fun waitTag(tag: String, ms: Long = 8_000) = compose.waitUntil(ms) { compose.onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty() }
    /**
     * The first run's "start". On a cold device the keyboard is still sliding while the test taps, and the tap
     * can land beside the button; then a parent taps again. What was on the screen is written down (setup.txt):
     * if the button is gone and home still does not come, the app is at fault and waitTag("map") fails.
     */
    private fun tapStart() {
        for (n in 1..3) {
            compose.onNodeWithTag("setup_start").performScrollTo().performClick()
            val gone = runCatching { compose.waitUntil(6_000) { !exists("setup_start") } }.isSuccess
            val error = if (exists("setup_error")) "with an error text" else ""
            android.util.Log.i("MaryamTest", "setup tap $n: ${if (gone) "worked" else "button still there $error"}")
            if (gone) return
            shot("setup_tap_lost_$n")
        }
    }

    private fun exists(tag: String) = compose.onAllNodes(hasTestTag(tag)).fetchSemanticsNodes().isNotEmpty()
    private fun back() { compose.onNodeWithTag("back").performClick(); compose.waitForIdle() }

    /** A young child who finishes a game is not left on the "well done" page: the next game starts by itself. */
    @Test fun youngChildMovesOnByItself() {
        ActivityScenario.launch(MainActivity::class.java).use {
            waitTag("setup_name", 30_000)
            compose.onNodeWithTag("setup_age_A2_3").performScrollTo().performClick()
            compose.onNodeWithTag("setup_pin").performScrollTo().performTextInput("1234")
            compose.onNodeWithTag("setup_pin2").performScrollTo().performTextInput("1234")
            tapStart()
            waitTag("map", 30_000)
            compose.onNodeWithTag("map").performScrollToNode(androidx.compose.ui.test.hasTestTag("zone_animals")); compose.onNodeWithTag("zone_animals").performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
            waitTag("zone_home")
            compose.onNodeWithTag("zone_home").performScrollToNode(hasTestTag("act_WHERE_ANIMAL"))
            compose.onNodeWithTag("act_WHERE_ANIMAL").performClick()
            var guard = 0
            while (!exists("quiz_done") && guard++ < 15) {
                waitTag("opt_ok", 10_000)
                compose.onNodeWithTag("opt_ok").performScrollTo().performClick()
                // the test clock does not move by itself: let the praise and the pause pass
                compose.mainClock.advanceTimeBy(4_000); compose.waitForIdle()
            }
            waitTag("quiz_done", 10_000)
            compose.mainClock.advanceTimeBy(3_000); compose.waitForIdle()
            waitTag("quiz_auto_next", 10_000)
            shot("young_done")
            // a few seconds later a new game is on screen, without pressing anything
            repeat(8) { compose.mainClock.advanceTimeBy(1_000); compose.waitForIdle() }
            compose.waitUntil(20_000) { !exists("quiz_done") && exists("quiz_screen") }
            waitTag("opt_ok", 10_000)
            shot("young_next_game")
        }
    }

    /** Draw a line, colour a picture, and open the sticker album. */
    @Test fun drawingAndStickers() {
        ActivityScenario.launch(MainActivity::class.java).use {
            waitTag("setup_name", 30_000)
            compose.onNodeWithTag("setup_pin").performScrollTo().performTextInput("1234")
            compose.onNodeWithTag("setup_pin2").performScrollTo().performTextInput("1234")
            tapStart()
            waitTag("map", 30_000)
            compose.onNodeWithTag("draw_open").performClick()
            waitTag("draw_screen")
            compose.onNodeWithTag("canvas").performScrollTo().performTouchInput { swipe(center - Offset(150f, 100f), center + Offset(150f, 120f), 400) }
            compose.onNodeWithTag("pick_color_blue").performScrollTo().performClick()
            compose.onNodeWithTag("canvas").performScrollTo().performTouchInput { swipe(centerLeft + Offset(40f, 0f), centerRight - Offset(40f, 0f), 400) }
            // every pen, a shade and a bigger size
            compose.onNodeWithTag("pen_size").performScrollTo().performTouchInput { swipeRight() }
            listOf("marker", "crayon", "spray", "rainbow").forEachIndexed { i, b ->
                compose.onNodeWithTag("brush_$b").performScrollTo().performClick()
                compose.onNodeWithTag("shade_${i % 5}").performScrollTo().performClick()
                compose.onNodeWithTag("canvas").performScrollTo().performTouchInput {
                    swipe(Offset(width * .15f, height * (.2f + i * .18f)), Offset(width * .85f, height * (.25f + i * .18f)), 300)
                }
            }
            shot("draw_free")
            compose.onNodeWithTag("draw_color").performScrollTo().performClick()
            compose.onNodeWithTag("canvas").performScrollTo().performTouchInput { click(Offset(width * .46f, height * .6f)); click(Offset(width * .1f, height * .2f)) }
            compose.onNodeWithTag("pick_color_red").performScrollTo().performClick()
            compose.onNodeWithTag("canvas").performScrollTo().performTouchInput { click(Offset(width * .46f, height * .3f)) }
            compose.waitForIdle(); shot("draw_coloring")
            // "colour it for me" on a new picture
            compose.onNodeWithTag("page_butterfly").performScrollTo().performClick()
            compose.onNodeWithTag("magic_fill").performScrollTo().performClick()
            compose.mainClock.advanceTimeBy(3_000); compose.waitForIdle(); shot("draw_magic")
            back(); waitTag("map")
            compose.onNodeWithTag("album_open").performClick()
            waitTag("album"); shot("album")
            back(); waitTag("map")
        }
    }

    /**
     * The home screen on this device: every part is on screen inside its width, the area cards never overlap,
     * every card opens, and the bottom bar takes the child to the right places.
     */
    @Test fun homeScreenFits() {
        ActivityScenario.launch(MainActivity::class.java).use {
            waitTag("setup_name", 30_000)
            compose.onNodeWithTag("setup_pin").performScrollTo().performTextInput("1234")
            compose.onNodeWithTag("setup_pin2").performScrollTo().performTextInput("1234")
            tapStart()
            waitTag("map", 30_000)
            shot("home_top")
            val root = compose.onNodeWithTag("map").fetchSemanticsNode().boundsInRoot
            fun box(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            fun inside(tag: String) {
                val b = box(tag)
                org.junit.Assert.assertTrue("$tag sticks out of the screen: $b (screen $root)", b.left >= root.left - 1 && b.right <= root.right + 1)
                org.junit.Assert.assertTrue("$tag has no size", b.width > 0 && b.height > 0)
            }
            listOf("parent_lock", "maryam_text", "stat_card", "stars", "level", "daily").forEach {
                compose.onNodeWithTag("map").performScrollToNode(hasTestTag(it)); inside(it)
            }
            listOf("bottom_bar", "bar_home", "album_open", "draw_open", "bar_reading", "bar_stories").forEach { inside(it) }
            // the area cards: inside the screen, big enough, and never on top of each other
            val cardTag = androidx.compose.ui.test.SemanticsMatcher("an area card") { n ->
                n.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag).let { it != null && it.startsWith("zone_") && it != "zone_home" }
            }
            for (z in ZONES) {
                compose.onNodeWithTag("map").performScrollToNode(hasTestTag("zone_${z.id}"))
                compose.waitForIdle()
                inside("zone_${z.id}")
                org.junit.Assert.assertTrue("zone_${z.id} is too small", box("zone_${z.id}").height >= 80f)
                // only cards really placed on screen (the grid keeps a few hidden ones ready for scrolling)
                val shown = compose.onAllNodes(cardTag).fetchSemanticsNodes()
                    .filter { it.layoutInfo.isPlaced && it.layoutInfo.isAttached && it.boundsInRoot.left >= root.left + 4 }
                    .distinctBy { it.config.getOrNull(androidx.compose.ui.semantics.SemanticsProperties.TestTag) }.map { it.boundsInRoot }
                for (i in shown.indices) for (j in i + 1 until shown.size) {
                    val r = shown[i].intersect(shown[j])
                    org.junit.Assert.assertFalse("two area cards overlap: ${shown[i]} / ${shown[j]}", r.width > 2 && r.height > 2)
                }
            }
            shot("home_cards")
            // every area opens (the parent setting opens locked ones in this test)
            for (z in ZONES) {
                compose.onNodeWithTag("map").performScrollToNode(hasTestTag("zone_${z.id}"))
                compose.onNodeWithTag("zone_${z.id}").performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
                compose.waitUntil(8_000) { exists("zone_home") || exists("stories_screen") }
                back(); waitTag("map")
            }
            // the bottom bar
            compose.onNodeWithTag("bar_reading").performClick(); waitTag("reading_path"); back(); waitTag("map")
            compose.onNodeWithTag("bar_stories").performClick(); waitTag("stories_screen"); back(); waitTag("map")
            compose.onNodeWithTag("bar_home").performClick(); compose.waitForIdle(); waitTag("hero")
        }
    }

    /** The reading path from start to end: syllables, words, sentences, then a little story. */
    @Test fun readingPath() {
        ActivityScenario.launch(MainActivity::class.java).use {
            waitTag("setup_name", 30_000)
            compose.onNodeWithTag("setup_pin").performScrollTo().performTextInput("1234")
            compose.onNodeWithTag("setup_pin2").performScrollTo().performTextInput("1234")
            tapStart()
            waitTag("map", 30_000)
            compose.onNodeWithTag("map").performScrollToNode(androidx.compose.ui.test.hasTestTag("zone_letters")); compose.onNodeWithTag("zone_letters").performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
            waitTag("zone_home")
            compose.onNodeWithTag("zone_home").performScrollToNode(hasTestTag("act_reading"))
            compose.onNodeWithTag("act_reading").performClick()
            waitTag("reading_path"); shot("read_path")
            compose.onNodeWithTag("read_level_0").performScrollTo().performClick()
            for (level in 0..2) {
                var guard = 0
                while (!exists("read_next_level") && guard++ < 12) {
                    waitTag("read_right", 10_000)
                    if (guard == 1) shot("read_level_$level")
                    compose.onNodeWithTag("read_right").performScrollTo().performClick()
                    compose.mainClock.advanceTimeBy(2_000); compose.waitForIdle()
                }
                waitTag("read_next_level", 10_000)
                compose.onNodeWithTag("read_next_level").performScrollTo().performClick()
            }
            waitTag("tale_cat"); shot("read_tales")
            compose.onNodeWithTag("tale_cat").performScrollTo().performClick()
            waitTag("tale_text"); shot("read_tale_page")
            repeat(4) { compose.onNodeWithTag("tale_next").performScrollTo().performClick(); compose.waitForIdle() }
            waitTag("tale_more"); shot("read_tale_done")
        }
    }

    /** After some play Maryam asks for a movement break, then the child goes where they wanted. */
    @Test fun movementBreak() {
        Settings(ctx).breaksOn = true
        Settings(ctx).breakEveryOverride = 3
        ActivityScenario.launch(MainActivity::class.java).use {
            waitTag("setup_name", 30_000)
            compose.onNodeWithTag("setup_pin").performScrollTo().performTextInput("1234")
            compose.onNodeWithTag("setup_pin2").performScrollTo().performTextInput("1234")
            tapStart()
            waitTag("map", 30_000)
            Thread.sleep(6_000)
            compose.onNodeWithTag("map").performScrollToNode(androidx.compose.ui.test.hasTestTag("zone_animals")); compose.onNodeWithTag("zone_animals").performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
            waitTag("break_screen")
            shot("09_break")
            waitTag("break_continue", 45_000)
            compose.onNodeWithTag("break_continue").performScrollTo().performClick()
            waitTag("zone_home")
        }
        Settings(ctx).breakEveryOverride = 0
    }

    /** Plays the whole kindergarten part, tapping the right answers, for a family and for a child whose mother comes alone. */
    @Test fun kindergartenDay() {
        ActivityScenario.launch(MainActivity::class.java).use {
            waitTag("setup_name", 30_000)
            compose.onNodeWithTag("setup_pin").performScrollTo().performTextInput("1234")
            compose.onNodeWithTag("setup_pin2").performScrollTo().performTextInput("1234")
            tapStart()
            waitTag("map", 30_000)
            fun openKinder() {
                compose.onNodeWithTag("map").performScrollToNode(hasTestTag("zone_kinder"))
                compose.onNodeWithTag("zone_kinder").performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
                waitTag("zone_home")
            }
            fun tap(tag: String) { compose.onAllNodes(hasTestTag(tag))[0].performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick); compose.waitForIdle() }
            /** Taps what moves a part forward until its last page. */
            fun play(part: String) {
                compose.onNodeWithTag("zone_home").performScrollToNode(hasTestTag("act_kg_$part"))
                compose.onNodeWithTag("act_kg_$part").performClick(); compose.waitForIdle()
                var g = 0
                while (!exists("kg_done") && g++ < 160) {
                    compose.mainClock.advanceTimeBy(600); compose.waitForIdle()
                    val bye = (0..2).firstOrNull { exists("kg_bye_$it") && !byeDone.contains(it) }
                    when {
                        exists("kg_done") -> {}
                        exists("kg_go") -> { byeDone.clear(); tap("kg_go") }
                        bye != null -> { if (bye == 1) shot("kg_goodbye"); byeDone.add(bye); tap("kg_bye_$bye") }
                        exists("kg_did_0") -> tap("kg_did_0")
                        exists("kg_dance") -> tap("kg_dance")
                        exists("kg_up") -> { if (g == 4) shot("kg_climbing"); tap("kg_up") }
                        exists("kg_bubble_0") -> tap("kg_bubble_${g % 4}")
                        exists("kg_ok") -> runCatching { tap("kg_ok") }
                    }
                }
                waitTag("kg_done", 10_000); shot("kg_done_$part")
                back(); waitTag("zone_home")
            }
            openKinder()
            listOf("morning", "bag", "door", "circle", "meal", "self", "slide", "bubbles", "freeze", "home").forEach { play(it) }
            // the parent chooses: only mama, and a first day; the story and the counter follow
            Settings(ctx).setKinderEscort(Settings(ctx).currentChildId, "mama")
            val c = java.util.Calendar.getInstance(); c.add(java.util.Calendar.DAY_OF_MONTH, 5)
            Settings(ctx).setKinderStart(Settings(ctx).currentChildId, java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(c.time))
            compose.onNodeWithTag("zone_home").performScrollToNode(hasTestTag("act_kg_count"))
            compose.onNodeWithTag("act_kg_count").performClick(); waitTag("kg_days"); shot("kg_count_5"); back(); waitTag("zone_home")
            play("door")
            back(); waitTag("map")
            compose.onNodeWithTag("parent_lock").performClick(); waitTag("pin_screen")
            "1234".forEach { compose.onNodeWithTag("pad_$it").performClick() }
            waitTag("parent_screen")
            compose.onNodeWithTag("kinder_tips").performScrollTo().performClick(); shot("kg_parent")
        }
    }
    private val byeDone = mutableSetOf<Int>()

    @Test fun openEverything() {
        ActivityScenario.launch(MainActivity::class.java).use {
            waitTag("setup_name")
            compose.onNodeWithTag("setup_pin").performScrollTo().performTextInput("1234")
            compose.onNodeWithTag("setup_pin2").performScrollTo().performTextInput("1234")
            tapStart()
            waitTag("map")
            val child = Child(1, "مريم")
            for (zone in ZONES) {
                compose.onNodeWithTag("map").performScrollToNode(hasTestTag("zone_${zone.id}"))
                compose.onNodeWithTag("zone_${zone.id}").performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
                if (zone.id == "stories") {
                    waitTag("stories_screen"); shot("z_stories")
                    for (s in Content.stories) {
                        compose.onNodeWithTag("stories_screen").performScrollToNode(hasTestTag("story_${s.id}"))
                        compose.onNodeWithTag("story_${s.id}").performClick()
                        waitTag("story_screen")
                        if (s.id == "rabbit" || s.id == "moon" || s.id == "iq_cat") shot("story_${s.id}")
                        if (s.id == "moon") {
                            // bedtime: listen with the screen dark, then a tap brings the page back
                            compose.onNodeWithTag("story_dark").performScrollTo().performClick()
                            waitTag("story_dark_screen"); shot("story_moon_dark")
                            compose.onNodeWithTag("story_dark_screen").performClick()
                            waitTag("story_screen")
                        }
                        var guard = 0
                        while (!exists("story_done") && guard++ < 20) {
                            when {
                                exists("story_next") -> compose.onNodeWithTag("story_next").performScrollTo().performClick()
                                exists("sq_ok") -> compose.onNodeWithTag("sq_ok").performScrollTo().performClick()
                            }
                            compose.waitForIdle(); Thread.sleep(300)
                        }
                        waitTag("story_done"); if (s.id == "rabbit") shot("story_done")
                        back(); waitTag("stories_screen")
                    }
                    back(); waitTag("map"); continue
                }
                waitTag("zone_home"); shot("z_${zone.id}")
                for (a in activitiesFor(zone, child, emptyList(), unlockAll = true)) {
                    compose.onNodeWithTag("zone_home").performScrollToNode(hasTestTag("act_${a.id}"))
                    compose.onNodeWithTag("act_${a.id}").performClick()
                    Thread.sleep(1200)
                    shot("a_${zone.id}_${a.id}")
                    back(); waitTag("zone_home")
                }
                back(); waitTag("map")
            }
            // parent report with some progress in it
            compose.onNodeWithTag("parent_lock").performClick(); waitTag("pin_screen")
            "1234".forEach { compose.onNodeWithTag("pad_$it").performClick() }
            waitTag("parent_screen")
            compose.onNodeWithTag("parent_screen").performScrollToNode(hasTestTag("report"))
            shot("p_report")
            compose.onNodeWithTag("parent_screen").performScrollToNode(hasTestTag("suggestion"))
            shot("p_report2")
        }
    }
}
