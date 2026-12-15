package com.maryamworld.app.ui.screens

import androidx.compose.foundation.background
import com.maryamworld.app.ui.components.soft
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maryamworld.app.AppViewModel
import com.maryamworld.app.content.Content
import com.maryamworld.app.data.Child
import com.maryamworld.app.ui.common.Pic
import com.maryamworld.app.ui.common.ScenePic
import com.maryamworld.app.ui.common.praise
import com.maryamworld.app.ui.components.BigButton
import com.maryamworld.app.ui.components.MaryamSays
import com.maryamworld.app.ui.maryam.MaryamEvent
import com.maryamworld.app.ui.maryam.encourageAfterWrong
import com.maryamworld.app.ui.maryam.rememberMaryam
import com.maryamworld.app.ui.theme.C
import kotlinx.coroutines.delay

val Night = Color(0xFF2B2550)
private val NightCard = Color(0xFF3A3366)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoriesScreen(vm: AppViewModel, onStory: (String) -> Unit) {
    val progress by vm.progress.collectAsState()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp).testTag("stories_screen"), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        MaryamSays("هل تريد قصة؟ اختر كتاباً!", MaryamEvent.Explaining.mood)
        Text("📖 قصص تعليمية", style = MaterialTheme.typography.titleLarge)
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Content.stories.filter { !it.bedtime && !it.iraqi && it.id !in Content.seasonStories }.forEach { s -> StoryTile(s, progress.any { it.skill == "story:${s.id}" }, false) { onStory(s.id) } }
        }
        Text("🌙 رمضان والعيد", style = MaterialTheme.typography.titleLarge, modifier = Modifier.testTag("season_shelf"))
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Content.stories.filter { it.id in Content.seasonStories }.forEach { s -> StoryTile(s, progress.any { it.skill == "story:${s.id}" }, false) { onStory(s.id) } }
        }
        Text("🌴 حكايات بلهجتنا العراقية", style = MaterialTheme.typography.titleLarge, modifier = Modifier.testTag("iraqi_shelf"))
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Content.stories.filter { it.iraqi }.forEach { s -> StoryTile(s, progress.any { it.skill == "story:${s.id}" }, false) { onStory(s.id) } }
        }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Night).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("🌙 حكاية قبل النوم", style = MaterialTheme.typography.titleLarge, color = Color.White)
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Content.stories.filter { it.bedtime }.forEach { s -> StoryTile(s, progress.any { it.skill == "story:${s.id}" }, true) { onStory(s.id) } }
            }
        }
    }
}

@Composable
private fun StoryTile(s: Content.Story, done: Boolean, night: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.width(150.dp).soft(RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp)).background(if (night) NightCard else C.White)
            .clickable(onClick = onClick).testTag("story_${s.id}").padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Pic(s.cover, 70.dp)
        Text(s.title, style = MaterialTheme.typography.titleMedium, color = if (night) Color.White else C.Ink, textAlign = TextAlign.Center)
        Text((if (done) "★ " else "") + "${s.pages.size} صفحات", style = MaterialTheme.typography.bodySmall, color = if (night) Color(0xFFC9C1F2) else C.Soft)
    }
}

/** Reads the story page by page with the current word highlighted, then asks simple questions. */
@Composable
fun StoryScreen(vm: AppViewModel, child: Child, storyId: String, onExit: () -> Unit) {
    val s = Content.stories.first { it.id == storyId }
    var page by remember { mutableIntStateOf(0) }
    var word by remember { mutableIntStateOf(-1) }
    // With sound off the child turns the pages; nothing moves by itself.
    var playing by remember { mutableStateOf(vm.soundOn) }
    var question by remember { mutableIntStateOf(-1) } // -1 = reading
    var wrongPick by remember { mutableStateOf(setOf<Int>()) }
    var done by remember { mutableStateOf(false) }
    var timeUp by remember { mutableStateOf(false) }
    // Bedtime: listen with the screen dark (no bright light before sleep, no questions)
    var dark by remember { mutableStateOf(false) }
    DimScreen(dark)
    val maryam = rememberMaryam(if (s.bedtime) MaryamEvent.Bedtime else MaryamEvent.Explaining)
    val ink = if (s.bedtime) Color.White else C.Ink
    val text = s.pages.getOrElse(page) { "" }
    val words = text.split(" ")

    if (s.bedtime && vm.bedtimeStartedAt == 0L) vm.bedtimeStartedAt = System.currentTimeMillis()
    fun timerOver() = s.bedtime && vm.storyMinutes > 0 && System.currentTimeMillis() - vm.bedtimeStartedAt > vm.storyMinutes * 60_000L

    // Read the page aloud; highlight the spoken word (Android 8+ reports it, older phones use a timer).
    LaunchedEffect(page, playing, question) {
        if (question >= 0 || !playing) { word = -1; return@LaunchedEffect }
        if (timerOver()) { timeUp = true; vm.speaker.stop(); return@LaunchedEffect }
        delay(500)
        val startedAt = System.currentTimeMillis()
        var finished = false
        val starts = words.runningFold(0) { acc, w -> acc + w.length + 1 }
        vm.speaker.say(text, "ar", key = "story_${s.id}_$page",
            onWord = { start, _ -> word = starts.indexOfLast { it <= start }.coerceAtLeast(0) },
            done = { finished = true })
        if (!vm.speaker.supportsWordTracking || vm.speaker.hasRecording("ar", "story_${s.id}_$page")) {
            for (i in words.indices) { if (finished) break; word = i; delay(450L + words[i].length * 40L) }
        }
        var waited = 0
        while (!finished && waited < 30_000) { delay(200); waited += 200 }
        // If the phone has no Arabic voice the speech ends at once: still leave time to look at the page.
        val minMs = words.size * 450L + 800L
        val spent = System.currentTimeMillis() - startedAt
        if (spent < minMs) delay(minMs - spent)
        word = -1
        delay(1200)
        if (page + 1 < s.pages.size) page++ else { question = if (dark) s.questions.size else 0; playing = false }
    }
    LaunchedEffect(question) {
        if (question in s.questions.indices) { maryam.setBase(MaryamEvent.Question); delay(300); vm.speaker.say(s.questions[question].q) }
        if (question >= s.questions.size && !done) {
            done = true
            vm.lessonDone("story:${s.id}")
            if (s.bedtime) { maryam.setBase(MaryamEvent.StoryEnd); vm.speaker.say("تصبحون على خير") }
            else { maryam.setBase(MaryamEvent.Achievement); maryam.react(MaryamEvent.LessonComplete); vm.speaker.say(com.maryamworld.app.content.VoiceLines.storyEnd(s)) }
        }
    }

    if (dark) {
        // whole screen black; a tap brings the pictures back
        Column(
            Modifier.fillMaxSize().background(Color.Black).clickable(onClickLabel = "أظهر الشاشة") { dark = false }.testTag("story_dark_screen"),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
        ) {
            Text("🌙", fontSize = 40.sp, modifier = Modifier.alpha(.35f))
            Text(if (timeUp || done) "تصبح على خير" else "اسمع الحكاية…", color = Color(0xFF55507A), style = MaterialTheme.typography.bodyLarge)
        }
        return
    }
    Column(
        Modifier.fillMaxSize().background(if (s.bedtime) Night else C.Cream).verticalScroll(rememberScrollState()).padding(14.dp).testTag("story_screen"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when {
            timeUp -> {
                LaunchedEffect(Unit) { maryam.setBase(MaryamEvent.Resting) }
                MaryamSays("انتهى وقت الحكايات. تصبح على خير 🌙", maryam.mood)
                BigButton("رجوع", Modifier.widthIn(min = 220.dp), color = C.Plum, tag = "story_exit", onClick = onExit)
            }
            done || question >= s.questions.size -> {
                MaryamSays(if (s.bedtime) "تصبح على خير يا ${child.name} 🌙" else "انتهت القصة! تعلّمنا: ${s.lesson}", maryam.mood)
                Text(s.title, style = MaterialTheme.typography.headlineMedium, color = ink, modifier = Modifier.testTag("story_done"))
                if (!s.bedtime) Text("★ ★ ★", fontSize = 36.sp, color = C.Sun, fontWeight = FontWeight.Bold)
                BigButton("مكتبة الحكايات", Modifier.widthIn(min = 220.dp), color = C.Plum, tag = "story_exit", onClick = onExit)
            }
            question in s.questions.indices -> {
                val q = s.questions[question]
                MaryamSays("سؤال عن القصة: ${q.q}", maryam.mood)
                q.options.forEachIndexed { i, o ->
                    BigButton(o, Modifier.fillMaxWidth().widthIn(max = 520.dp),
                        color = if (i in wrongPick) C.Peach else if (s.bedtime) NightCard else C.White,
                        textColor = if (s.bedtime) Color.White else C.Ink, tag = if (i == q.answer) "sq_ok" else "sq_no") {
                        if (i == q.answer) {
                            vm.answer("storyQ:${s.id}:$question", true, wrongPick.isEmpty())
                            maryam.react(MaryamEvent.Correct); vm.speaker.say(praise(child))
                            wrongPick = emptySet(); question++
                        } else {
                            wrongPick = wrongPick + i; vm.answer("storyQ:${s.id}:$question", false, false)
                            maryam.react(MaryamEvent.Wrong); vm.speaker.say(encourageAfterWrong(child.isGirl))
                        }
                    }
                }
            }
            else -> {
                ScenePic("story_${s.id}_$page")
                Text(
                    buildAnnotatedString {
                        words.forEachIndexed { i, w ->
                            if (i == word) withStyle(SpanStyle(background = C.Sun.copy(alpha = .8f), color = C.Ink)) { append(w) } else append(w)
                            if (i < words.lastIndex) append(" ")
                        }
                    },
                    color = ink, fontSize = 24.sp, lineHeight = 40.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(if (s.bedtime) NightCard else C.White).padding(16.dp).testTag("story_text"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    BigButton("→", color = C.White, textColor = C.Ink, enabled = page > 0, tag = "story_prev") { vm.speaker.stop(); page-- }
                    BigButton(if (playing) "⏸️ إيقاف" else "▶️ اقرأ لي", color = if (s.bedtime) C.Plum else C.Coral, tag = "story_play") {
                        if (playing) vm.speaker.stop(); playing = !playing
                    }
                    BigButton("←", color = C.White, textColor = C.Ink, tag = "story_next") {
                        vm.speaker.stop(); if (page + 1 < s.pages.size) page++ else { question = 0; playing = false }
                    }
                }
                if (s.bedtime) BigButton("🌙 اسمع والشاشة مطفأة", color = NightCard, textColor = Color.White, tag = "story_dark") {
                    dark = true; if (!playing) playing = true
                }
                Text("صفحة ${page + 1} من ${s.pages.size}", style = MaterialTheme.typography.bodySmall, color = if (s.bedtime) Color(0xFFC9C1F2) else C.Soft)
            }
        }
    }
}

/** Turns the screen brightness right down while [on] (bedtime listening), and back when it ends. */
@Composable
private fun DimScreen(on: Boolean) {
    val activity = LocalContext.current as? android.app.Activity ?: return
    DisposableEffect(on) {
        val w = activity.window
        val old = w.attributes.screenBrightness
        if (on) w.attributes = w.attributes.apply { screenBrightness = 0.02f }
        onDispose { if (on) w.attributes = w.attributes.apply { screenBrightness = old } }
    }
}
