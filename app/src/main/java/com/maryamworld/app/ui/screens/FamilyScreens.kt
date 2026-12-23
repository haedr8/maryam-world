package com.maryamworld.app.ui.screens

import android.annotation.SuppressLint
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maryamworld.app.AppViewModel
import com.maryamworld.app.content.Content
import com.maryamworld.app.content.Family
import com.maryamworld.app.content.Item
import com.maryamworld.app.content.VoiceLines.P
import com.maryamworld.app.data.AgeGroup
import com.maryamworld.app.data.Child
import com.maryamworld.app.ui.common.Celebrate
import com.maryamworld.app.ui.common.ColorDot
import com.maryamworld.app.ui.common.Pic
import com.maryamworld.app.ui.common.ScenePic
import com.maryamworld.app.ui.common.praise
import com.maryamworld.app.ui.components.BigButton
import com.maryamworld.app.ui.components.MaryamSays
import com.maryamworld.app.ui.components.soft
import com.maryamworld.app.ui.maryam.MaryamEvent
import com.maryamworld.app.ui.maryam.encourageAfterWrong
import com.maryamworld.app.ui.maryam.rememberMaryam
import com.maryamworld.app.ui.theme.C
import kotlinx.coroutines.delay

private val AuntPink = Color(0xFFFFE6F0)

internal fun AppViewModel.say(p: P, done: (() -> Unit)? = null) = speaker.say(p.text, p.lang, key = p.key, done = done)

/** Says the lines one after another. */
internal fun AppViewModel.sayAll(lines: List<P>, done: (() -> Unit)? = null) {
    if (lines.isEmpty()) { done?.invoke(); return }
    say(lines.first()) { sayAll(lines.drop(1), done) }
}

/** A cousin (Abu al-Hassan or Layan) and a speech bubble. */
@Composable
fun CousinSays(text: String, who: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().testTag("cousin_says"), verticalAlignment = Alignment.Bottom) {
        Box(Modifier.size(92.dp).soft(CircleShape).clip(CircleShape).background(AuntPink).border(4.dp, C.White, CircleShape), contentAlignment = Alignment.TopCenter) {
            Pic(who, 110.dp, Modifier.padding(top = 4.dp))
        }
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f).padding(bottom = 12.dp).soft(RoundedCornerShape(22.dp)).background(C.White, RoundedCornerShape(22.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp))
    }
}

/** The two cousins standing together (top of the area and the end of a story). */
@Composable
fun CousinsTogether(height: Dp, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy((-14).dp)) {
        Pic(Family.HASSAN, height, description = "أبو الحسن")
        Pic(Family.LAYAN, height * .82f, description = "ليان")
    }
}

// =====================================================================================
// قصص «انت اختار»
// =====================================================================================

private sealed interface Step {
    data class Intro(val i: Int) : Step
    data object Ask : Step
    data class Outcome(val good: Boolean, val i: Int) : Step
    data object End : Step
}

@Composable
fun ChoiceStoryScreen(vm: AppViewModel, child: Child, storyId: String, onExit: () -> Unit) {
    val s = Family.stories.first { it.id == storyId }
    var step by remember { mutableStateOf<Step>(Step.Intro(0)) }
    var triedBad by remember { mutableStateOf(false) }
    val maryam = rememberMaryam(MaryamEvent.Explaining)
    val page: Family.Page? = when (val st = step) {
        is Step.Intro -> s.intro[st.i]
        is Step.Outcome -> (if (st.good) s.good else s.bad).pages[st.i]
        else -> null
    }
    LaunchedEffect(step) {
        delay(300)
        when (val st = step) {
            Step.Ask -> { maryam.setBase(MaryamEvent.Question); vm.sayAll(listOf(s.ask, Family.choose)) }
            Step.End -> {
                maryam.setBase(MaryamEvent.Achievement); maryam.react(MaryamEvent.LessonComplete); Celebrate.fire()
                vm.lessonDone("lesson:choice_${s.id}"); vm.say(s.lesson)
            }
            is Step.Outcome -> { if (!st.good) maryam.setBase(MaryamEvent.Wrong); page?.let { vm.say(it.line) } }
            else -> page?.let { vm.say(it.line) }
        }
    }
    fun next() {
        vm.speaker.stop()
        step = when (val st = step) {
            is Step.Intro -> if (st.i + 1 < s.intro.size) Step.Intro(st.i + 1) else Step.Ask
            is Step.Outcome -> {
                val pages = if (st.good) s.good.pages else s.bad.pages
                when { st.i + 1 < pages.size -> Step.Outcome(st.good, st.i + 1); st.good -> Step.End; else -> Step.Ask }
            }
            else -> st
        }
    }
    Column(
        Modifier.fillMaxSize().background(AuntPink).verticalScroll(rememberScrollState()).padding(14.dp).testTag("choice_screen"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        when (val st = step) {
            Step.Ask -> {
                MaryamSays(s.ask.text, maryam.mood)
                ScenePic(s.intro.last().scene)
                listOf(true, false).let { if (triedBad) it else it.shuffled(remember(storyId) { kotlin.random.Random(storyId.hashCode()) }) }.forEach { good ->
                    val c = if (good) s.good else s.bad
                    BigButton(c.label.text, Modifier.fillMaxWidth().widthIn(max = 520.dp), color = C.White, textColor = C.Ink, tag = if (good) "choice_good" else "choice_bad") {
                        vm.speaker.stop()
                        vm.answer("choice:${s.id}", good, !triedBad)
                        if (good) maryam.react(MaryamEvent.Correct) else triedBad = true
                        step = Step.Outcome(good, 0)
                    }
                }
            }
            Step.End -> {
                MaryamSays(s.lesson.text, maryam.mood)
                CousinsTogether(150.dp)
                Text("★ ★ ★", fontSize = 36.sp, color = C.Sun, fontWeight = FontWeight.Bold, modifier = Modifier.testTag("choice_done"))
                BigButton("بيت العمّة", Modifier.widthIn(min = 220.dp), color = C.Coral, tag = "choice_exit", onClick = onExit)
            }
            else -> {
                val p = page!!
                ScenePic(p.scene)
                Text(p.line.text, color = C.Ink, fontSize = 23.sp, lineHeight = 38.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(C.White).padding(16.dp).testTag("choice_text"))
                val bad = st is Step.Outcome && !st.good && st.i == s.bad.pages.lastIndex
                BigButton(if (bad) "🔄 " + Family.retry.text else "التالي ←", color = if (bad) C.Peach else C.Coral, tag = "choice_next") {
                    if (bad) { vm.say(Family.retry); step = Step.Ask } else next()
                }
            }
        }
    }
}

// =====================================================================================
// العبوا سوا: two children on one phone
// =====================================================================================

private fun coopPool(theme: String): List<Item> = when (theme) {
    "animals" -> Content.animals.all
    "fruits" -> Content.plants.categories.first { it.id == "fruits" }.items
    else -> Content.home.all.filter { it.color == null }
}

private fun coopPrompt(theme: String, a: Item) = if (theme == "animals") "أين ${a.ar}؟" else "اختر صورة: ${a.ar}"

const val COOP_ROUNDS = 6

@Composable
fun CoopGame(vm: AppViewModel, child: Child, theme: String, onExit: () -> Unit) {
    val pool = remember(theme) { coopPool(theme) }
    val n = if (child.age == AgeGroup.A2_3) 3 else 4
    var round by remember { mutableIntStateOf(0) }
    var target by remember { mutableStateOf(pool.random()) }
    var optsA by remember { mutableStateOf(listOf<Item>()) }
    var optsB by remember { mutableStateOf(listOf<Item>()) }
    var foundA by remember { mutableStateOf(false) }
    var foundB by remember { mutableStateOf(false) }
    var wrongA by remember { mutableStateOf<String?>(null) }
    var wrongB by remember { mutableStateOf<String?>(null) }
    var done by remember { mutableStateOf(false) }
    var started by remember { mutableStateOf(false) }

    fun newRound() {
        val t = pool.filter { it.id != target.id }.random()
        val others = pool.filter { it.id != t.id }.shuffled().take(n - 1)
        target = t
        optsA = (others + t).shuffled(); optsB = (others + t).shuffled()
        foundA = false; foundB = false; wrongA = null; wrongB = null
        vm.speaker.say(coopPrompt(theme, t))
    }
    LaunchedEffect(Unit) {
        vm.say(Family.coopIntro) { started = true; newRound() }
        delay(9000); if (!started) { started = true; newRound() } // sound off or a short recording
    }
    LaunchedEffect(foundA, foundB) {
        if (foundA && foundB && !done) {
            Celebrate.fire(); vm.say(Family.coopBoth)
            delay(2200)
            if (round + 1 >= COOP_ROUNDS) { done = true; vm.lessonDone("lesson:coop_$theme"); vm.say(Family.coopDone) }
            else { round++; newRound() }
        }
    }
    fun pick(player: Int, it: Item) {
        if (it.id == target.id) {
            vm.answer("coop:${theme}:${target.id}", true, (if (player == 0) wrongA else wrongB) == null)
            if (player == 0) foundA = true else foundB = true
            if (!(foundA && foundB)) vm.say(Family.coopWait)
        } else {
            if (player == 0) wrongA = it.id else wrongB = it.id
            vm.speaker.say(coopPrompt(theme, target))
        }
    }

    if (done) {
        Column(Modifier.fillMaxSize().background(AuntPink).padding(14.dp).testTag("coop_done"), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)) {
            CousinsTogether(170.dp)
            Text(Family.coopDone.text, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
            Text("★ ★ ★", fontSize = 36.sp, color = C.Sun, fontWeight = FontWeight.Bold)
            BigButton("العبوا مرة ثانية", Modifier.widthIn(min = 220.dp), color = C.Coral, tag = "coop_again") { round = 0; done = false; newRound() }
            BigButton("رجوع", Modifier.widthIn(min = 220.dp), color = C.White, textColor = C.Ink, tag = "coop_exit", onClick = onExit)
        }
        return
    }
    BoxWithConstraints(Modifier.fillMaxSize().background(AuntPink).testTag("coop_screen")) {
        val wide = maxWidth > maxHeight
        @Composable
        fun Half(player: Int, mod: Modifier) {
            val found = if (player == 0) foundA else foundB
            val wrong = if (player == 0) wrongA else wrongB
            val opts = if (player == 0) optsA else optsB
            Column(mod.padding(8.dp).clip(RoundedCornerShape(26.dp)).background(if (player == 0) Color(0xFFE3F0FF) else Color(0xFFFFF0D6)).padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (player == 0) "👧 ${child.name}" else "🧒 صاحبي", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.width(10.dp))
                    Text(if (found) "✅" else "🔎 ${target.ar}", style = MaterialTheme.typography.titleLarge, color = C.Head)
                }
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    val cell = minOf(maxWidth / 2.2f, maxHeight / 2.3f, 150.dp)
                    FlowRow2(opts, cell) { it ->
                        val isWrong = it.id == wrong
                        val isRight = found && it.id == target.id
                        val k by animateFloatAsState(if (isRight) 1.12f else 1f, tween(250), label = "k")
                        Box(Modifier.size(cell).scale(k).soft(RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
                            .background(when { isRight -> C.Mint.copy(alpha = .35f); isWrong -> C.Peach.copy(alpha = .35f); else -> C.White })
                            .clickable(enabled = !found) { pick(player, it) }.testTag("coop_${player}_${if (it.id == target.id) "ok" else "no"}"),
                            contentAlignment = Alignment.Center) { Pic(it.img, cell * .78f, description = it.ar) }
                    }
                }
            }
        }
        if (wide) Row(Modifier.fillMaxSize()) { Half(0, Modifier.weight(1f)); Half(1, Modifier.weight(1f)) }
        else Column(Modifier.fillMaxSize()) {
            // the friend sits opposite: their half is turned round
            Half(1, Modifier.weight(1f).rotate(180f))
            Text("الجولة ${round + 1} من $COOP_ROUNDS", style = MaterialTheme.typography.bodySmall, color = C.Soft, modifier = Modifier.align(Alignment.CenterHorizontally))
            Half(0, Modifier.weight(1f))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FlowRow2(items: List<Item>, cell: Dp, content: @Composable (Item) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp), maxItemsInEachRow = 2) {
        items.forEach { content(it) }
    }
}

// =====================================================================================
// صيد الكنز
// =====================================================================================

const val HUNT_ROUND = 6

@Composable
fun HuntScreen(vm: AppViewModel, child: Child, onExit: () -> Unit) {
    val order = remember { Family.clues.indices.shuffled() }
    var pos by remember { mutableIntStateOf(0) }
    var found by remember { mutableIntStateOf(0) }
    var done by remember { mutableStateOf(false) }
    val clue = Family.clues[order[pos % order.size]]
    LaunchedEffect(Unit) { vm.sayAll(listOf(Family.huntIntro, Family.huntSafe, clue.line)) }
    Column(
        Modifier.fillMaxSize().background(AuntPink).verticalScroll(rememberScrollState()).padding(14.dp).testTag("hunt_screen"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (done) {
            CousinsTogether(170.dp)
            Text(Family.huntDone.text, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center, modifier = Modifier.testTag("hunt_done"))
            Text("★ ★ ★", fontSize = 36.sp, color = C.Sun, fontWeight = FontWeight.Bold)
            BigButton("نلعب مرة ثانية", Modifier.widthIn(min = 220.dp), color = C.Coral, tag = "hunt_again") { done = false; found = 0; pos++; vm.say(Family.clues[order[pos % order.size]].line) }
            BigButton("رجوع", Modifier.widthIn(min = 220.dp), color = C.White, textColor = C.Ink, tag = "hunt_exit", onClick = onExit)
            return@Column
        }
        Text("🛡️ " + Family.huntSafe.text, style = MaterialTheme.typography.bodySmall, color = C.Ink, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(C.White.copy(alpha = .7f)).padding(10.dp))
        CousinSays(clue.line.text, clue.who)
        Box(Modifier.size(200.dp).soft(RoundedCornerShape(36.dp)).clip(RoundedCornerShape(36.dp)).background(C.White).clickable(onClickLabel = "اسمع اللغز") { vm.say(clue.line) }.testTag("hunt_pic"),
            contentAlignment = Alignment.Center) {
            val color = if (clue.pic.startsWith("color_")) Content.plants.all.firstOrNull { it.id == clue.pic }?.color else null
            if (color != null) ColorDot(color, 140.dp) else Pic(clue.pic, 150.dp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(HUNT_ROUND) { Text(if (it < found) "⭐" else "☆", fontSize = 26.sp, color = C.Sun) }
        }
        BigButton("لگيته! ✅", Modifier.widthIn(min = 240.dp), color = C.Mint, tag = "hunt_found") {
            vm.answer("hunt:${clue.line.key}", true, true); found++
            if (found >= HUNT_ROUND) { done = true; Celebrate.fire(); vm.lessonDone("lesson:hunt"); vm.say(Family.huntDone) }
            else { pos++; vm.say(Family.huntFound) { vm.say(Family.clues[order[pos % order.size]].line) } }
        }
        BigButton("لغز ثاني 🔄", Modifier.widthIn(min = 240.dp), color = C.White, textColor = C.Ink, tag = "hunt_skip") {
            pos++; vm.say(Family.clues[order[pos % order.size]].line)
        }
    }
}

// =====================================================================================
// مشاعري
// =====================================================================================

@SuppressLint("DiscouragedApi")
@Composable
internal fun MaryamFacePic(pic: String, size: Dp, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val id = remember(pic) { ctx.resources.getIdentifier("maryam_$pic", "drawable", ctx.packageName) }
    if (id != 0) Image(painterResource(id), contentDescription = null, contentScale = ContentScale.Fit, modifier = modifier.size(size))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FeelingsScreen(vm: AppViewModel, child: Child) {
    var open by remember { mutableStateOf<Family.Feeling?>(null) }
    val maryam = rememberMaryam(MaryamEvent.Explaining)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp).testTag("feelings_screen"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val f = open
        if (f != null) {
            LaunchedEffect(f) { vm.sayAll(listOf(f.title, f.whenLine, f.tip)); vm.seen("feeling:${f.id}") }
            MaryamFacePic(f.pic, 230.dp)
            Text(f.title.text, style = MaterialTheme.typography.headlineMedium, color = C.Head, modifier = Modifier.testTag("feeling_title"))
            Text(f.whenLine.text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp).clip(RoundedCornerShape(20.dp)).background(C.White).padding(14.dp))
            Text("💡 " + f.tip.text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp).clip(RoundedCornerShape(20.dp)).background(C.Sun.copy(alpha = .25f)).padding(14.dp))
            BigButton("🔊 اسمع مرة ثانية", color = C.Plum, tag = "feeling_again") { vm.sayAll(listOf(f.title, f.whenLine, f.tip)) }
            BigButton("كل المشاعر", color = C.White, textColor = C.Ink, tag = "feeling_back") { vm.speaker.stop(); open = null }
            return@Column
        }
        MaryamSays("هذه وجوه مريم. كيف تشعر اليوم؟", maryam.mood)
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Family.feelings.forEach { x ->
                Column(Modifier.width(150.dp).soft(RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp)).background(C.White)
                    .clickable { open = x }.testTag("feeling_${x.id}").padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    MaryamFacePic(x.pic, 120.dp)
                    Text(x.name, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

/** «كيف تشعر مريم؟»: a situation, three of Maryam's faces. */
@Composable
fun FeelQuizScreen(vm: AppViewModel, child: Child, onExit: () -> Unit) {
    val qs = remember { Family.feelQuestions.shuffled().take(if (child.age == AgeGroup.A2_3) 4 else 6) }
    var i by remember { mutableIntStateOf(0) }
    var wrong by remember { mutableStateOf(setOf<String>()) }
    val maryam = rememberMaryam(MaryamEvent.Question)
    val q = qs.getOrNull(i)
    val opts = remember(i) {
        q?.let { x -> (Family.feelings.filter { it.id != x.answer && !(x.answer == "happy" && it.id == "excited") && !(x.answer == "excited" && it.id == "happy") }.shuffled().take(2) + Family.feelings.first { it.id == x.answer }).shuffled() }.orEmpty()
    }
    LaunchedEffect(i) {
        if (q != null) { delay(300); vm.say(q.line) }
        else { Celebrate.fire(); maryam.react(MaryamEvent.LessonComplete); vm.lessonDone("lesson:feel_quiz"); vm.speaker.say(if (child.isGirl) "أنهيتِ اللعبة! أنتِ رائعة" else "أنهيتَ اللعبة! أنتَ رائع") }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp).testTag("feelquiz_screen"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (q == null) {
            MaryamSays(if (child.isGirl) "أنهيتِ اللعبة! أنتِ رائعة" else "أنهيتَ اللعبة! أنتَ رائع", maryam.mood)
            Text("★ ★ ★", fontSize = 36.sp, color = C.Sun, fontWeight = FontWeight.Bold, modifier = Modifier.testTag("feelquiz_done"))
            BigButton("رجوع", Modifier.widthIn(min = 220.dp), color = C.Plum, tag = "feelquiz_exit", onClick = onExit)
            return@Column
        }
        MaryamSays(q.line.text, maryam.mood)
        Text("${i + 1} / ${qs.size}", style = MaterialTheme.typography.bodySmall, color = C.Soft)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)) {
            opts.forEach { f ->
                Column(Modifier.weight(1f).widthIn(max = 180.dp).soft(RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
                    .background(if (f.id in wrong) C.Peach.copy(alpha = .4f) else C.White)
                    .clickable {
                        if (f.id == q.answer) {
                            vm.answer("feel:${q.answer}", true, wrong.isEmpty()); maryam.react(MaryamEvent.Correct)
                            vm.speaker.say(praise(child)); wrong = emptySet(); i++
                        } else { wrong = wrong + f.id; vm.answer("feel:${q.answer}", false, false); maryam.react(MaryamEvent.Wrong); vm.speaker.say(encourageAfterWrong(child.isGirl)) }
                    }.testTag(if (f.id == q.answer) "feelq_ok" else "feelq_no").padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    MaryamFacePic(f.pic, 110.dp)
                    Text(f.name, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

/** Calm breathing: the circle grows (breathe in) and shrinks (breathe out), four times. */
@Composable
fun BreatheScreen(vm: AppViewModel, child: Child, onExit: () -> Unit) {
    var phase by remember { mutableIntStateOf(-1) } // -1 intro, 0..7 in/out, 8 done
    val inhale = phase in 0..7 && phase % 2 == 0
    val k by animateFloatAsState(if (inhale) 1f else .55f, tween(if (phase < 0) 300 else 3800), label = "breath")
    LaunchedEffect(Unit) {
        var ready = false
        vm.say(Family.breatheIntro) { ready = true }
        var w = 0; while (!ready && w < 6000) { delay(100); w += 100 }
        for (p in 0..7) { phase = p; vm.say(if (p % 2 == 0) Family.breatheIn else Family.breatheOut); delay(4200) }
        phase = 8; vm.lessonDone("lesson:breathe"); vm.say(Family.breatheDone)
    }
    Column(Modifier.fillMaxSize().background(Color(0xFFE8F4FF)).padding(14.dp).testTag("breathe_screen"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically)) {
        Text(when { phase < 0 -> Family.breatheIntro.text; phase >= 8 -> Family.breatheDone.text; inhale -> "🌬️ " + Family.breatheIn.text; else -> "😌 " + Family.breatheOut.text },
            style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center, color = C.Head, modifier = Modifier.testTag("breathe_text"))
        Box(Modifier.size(260.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(260.dp).scale(k).clip(CircleShape).background(C.Sky.copy(alpha = .35f)))
            Box(Modifier.size(200.dp).scale(k).clip(CircleShape).background(C.Sky.copy(alpha = .45f)))
            MaryamFacePic(if (phase >= 8) "happy" else "sleepy", 150.dp)
        }
        if (phase in 0..7) Text("${phase / 2 + 1} / 4", style = MaterialTheme.typography.titleMedium, color = C.Soft)
        if (phase >= 8) BigButton("رجوع", Modifier.widthIn(min = 220.dp), color = C.Sky, tag = "breathe_exit", onClick = onExit)
    }
}

// =====================================================================================
// رمضان والعيد
// =====================================================================================

/** A sung song with its words on screen; background music stays quiet here. */
@Composable
fun SongScreen(vm: AppViewModel, songId: String, onExit: () -> Unit) {
    val song = Family.songs.firstOrNull { it.id == songId } ?: Family.songs.first()
    var playing by remember { mutableStateOf(false) }
    var round by remember { mutableIntStateOf(0) }
    LaunchedEffect(round) {
        playing = true
        vm.speaker.playSong(song.id) { playing = false; vm.lessonDone("lesson:song_${song.id}") }
    }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { vm.speaker.stop() } }
    Column(Modifier.fillMaxSize().background(Color(0xFFEDE8FF)).verticalScroll(rememberScrollState()).padding(16.dp).testTag("song_screen"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("🎵 " + song.title, style = MaterialTheme.typography.headlineMedium, color = C.Head, textAlign = TextAlign.Center)
        Pic(song.pic, 150.dp)
        song.lyrics.forEach {
            Text(it, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, color = C.Head,
                modifier = Modifier.fillMaxWidth().soft(RoundedCornerShape(18.dp)).background(C.White, RoundedCornerShape(18.dp)).padding(12.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (playing) BigButton("⏹ إيقاف", color = C.Sky, tag = "song_stop") { vm.speaker.stop(); playing = false }
            else BigButton("▶ مرة ثانية", color = C.Sky, tag = "song_again") { round++ }
            BigButton("رجوع", color = C.Sky, tag = "song_exit", onClick = onExit)
        }
    }
}

/** Where we are in the Islamic year (Umm al-Qura; the real start depends on seeing the moon). */
data class HijriNow(val month: Int, val day: Int, val daysToRamadan: Int)

fun hijriNow(): HijriNow? = runCatching {
    val ic = android.icu.util.IslamicCalendar()
    ic.calculationType = android.icu.util.IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
    val month = ic.get(android.icu.util.Calendar.MONTH); val day = ic.get(android.icu.util.Calendar.DAY_OF_MONTH)
    var n = 0
    val c = ic.clone() as android.icu.util.IslamicCalendar
    while (!(c.get(android.icu.util.Calendar.MONTH) == android.icu.util.IslamicCalendar.RAMADAN && c.get(android.icu.util.Calendar.DAY_OF_MONTH) == 1) && n < 400) {
        c.add(android.icu.util.Calendar.DAY_OF_MONTH, 1); n++
    }
    HijriNow(month, day, n)
}.getOrNull()

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RamadanDaysScreen(vm: AppViewModel, child: Child) {
    val h = remember { hijriNow() }
    val inRamadan = h?.month == android.icu.util.IslamicCalendar.RAMADAN
    val eid = h != null && ((h.month == android.icu.util.IslamicCalendar.SHAWWAL && h.day <= 3) ||
        (h.month == android.icu.util.IslamicCalendar.DHU_AL_HIJJAH && h.day in 10..13))
    LaunchedEffect(Unit) { vm.say(when { eid -> Family.eidNow; inRamadan -> Family.ramadanNow; else -> Family.ramadanSoon }) }
    Column(Modifier.fillMaxSize().background(Color(0xFF2B2550)).verticalScroll(rememberScrollState()).padding(16.dp).testTag("ramadan_days"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Pic("crescent", 110.dp)
        when {
            h == null -> Text("🌙 رمضان كريم", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            eid -> {
                Text("🎉 " + Family.eidNow.text, style = MaterialTheme.typography.headlineMedium, color = Color.White, textAlign = TextAlign.Center)
                Pic("gift", 120.dp)
            }
            inRamadan -> {
                Text(Family.ramadanNow.text, style = MaterialTheme.typography.headlineMedium, color = Color.White, textAlign = TextAlign.Center)
                Text("اليوم ${h.day} من رمضان", style = MaterialTheme.typography.titleLarge, color = C.Sun, modifier = Modifier.testTag("ramadan_day"))
                FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (d in 1..30) Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                        Pic("lantern", 36.dp,
                            colorFilter = if (d <= h.day) null else androidx.compose.ui.graphics.ColorFilter.tint(Color(0x66FFFFFF)))
                    }
                }
            }
            else -> {
                Text(Family.ramadanSoon.text, style = MaterialTheme.typography.headlineMedium, color = Color.White, textAlign = TextAlign.Center)
                Text("${h.daysToRamadan}", fontSize = 72.sp, color = C.Sun, fontWeight = FontWeight.Bold, modifier = Modifier.testTag("ramadan_count"))
                Text("يوماً تقريباً حتى رمضان", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Pic("lantern", 120.dp)
            }
        }
        Text("التاريخ تقريبي، وبداية الشهر تكون برؤية الهلال.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFC9C1F2), textAlign = TextAlign.Center)
    }
}

/** Ramadan and Eid questions: text or picture answers, the right answer is explained aloud. */
@Composable
fun RamadanQuizScreen(vm: AppViewModel, child: Child, onExit: () -> Unit) {
    val qs = remember { Family.ramadanQuestions.shuffled() }
    var i by remember { mutableIntStateOf(0) }
    var wrong by remember { mutableStateOf(setOf<Int>()) }
    var solved by remember { mutableStateOf(false) }
    val maryam = rememberMaryam(MaryamEvent.Question)
    val q = qs.getOrNull(i)
    LaunchedEffect(i) {
        if (q != null) { delay(300); vm.say(q.line) }
        else { Celebrate.fire(); maryam.react(MaryamEvent.LessonComplete); vm.lessonDone("lesson:ram_quiz"); vm.speaker.say(if (child.isGirl) "أنهيتِ اللعبة! أنتِ رائعة" else "أنهيتَ اللعبة! أنتَ رائع") }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp).testTag("ramquiz_screen"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (q == null) {
            MaryamSays(if (child.isGirl) "أنهيتِ اللعبة! أنتِ رائعة" else "أنهيتَ اللعبة! أنتَ رائع", maryam.mood)
            Text("★ ★ ★", fontSize = 36.sp, color = C.Sun, fontWeight = FontWeight.Bold, modifier = Modifier.testTag("ramquiz_done"))
            BigButton("رجوع", Modifier.widthIn(min = 220.dp), color = C.Plum, tag = "ramquiz_exit", onClick = onExit)
            return@Column
        }
        MaryamSays(if (solved) q.say.text else q.line.text, maryam.mood)
        q.options.forEachIndexed { n, o ->
            Row(Modifier.fillMaxWidth().widthIn(max = 560.dp).soft(RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
                .background(when { solved && n == q.answer -> C.Mint.copy(alpha = .35f); n in wrong -> C.Peach.copy(alpha = .4f); else -> C.White })
                .clickable(enabled = !solved) {
                    if (n == q.answer) {
                        solved = true; vm.answer("ramq:${q.line.key}", true, wrong.isEmpty()); maryam.react(MaryamEvent.Correct)
                        vm.say(q.say)
                    } else { wrong = wrong + n; vm.answer("ramq:${q.line.key}", false, false); maryam.react(MaryamEvent.Wrong); vm.speaker.say(encourageAfterWrong(child.isGirl)) }
                }.testTag(if (n == q.answer) "ramq_ok" else "ramq_no").then(Modifier.defaultMinSize(minHeight = 64.dp)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                if (o.pic != null) { Pic(o.pic, 64.dp); Spacer(Modifier.width(10.dp)) }
                Text(o.text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            }
        }
        if (solved) BigButton("التالي ←", color = C.Coral, tag = "ramq_next") { vm.speaker.stop(); solved = false; wrong = emptySet(); i++ }
    }
}
