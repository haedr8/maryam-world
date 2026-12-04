package com.maryamworld.app.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maryamworld.app.AppViewModel
import com.maryamworld.app.data.Child
import com.maryamworld.app.games.Opt
import com.maryamworld.app.games.QuizEngine
import com.maryamworld.app.games.QuizKind
import com.maryamworld.app.games.SkillStat
import com.maryamworld.app.games.Visual
import com.maryamworld.app.ui.common.ColorDot
import com.maryamworld.app.ui.common.Pic
import com.maryamworld.app.ui.common.ScenePic
import com.maryamworld.app.ui.common.ShapeView
import com.maryamworld.app.ui.common.arDigits
import com.maryamworld.app.ui.common.praise
import com.maryamworld.app.ui.components.BigButton
import com.maryamworld.app.ui.components.MaryamSays
import com.maryamworld.app.ui.components.squish
import com.maryamworld.app.ui.maryam.MaryamEvent
import com.maryamworld.app.ui.maryam.encourageAfterWrong
import com.maryamworld.app.ui.maryam.rememberMaryam
import com.maryamworld.app.ui.screens.lessonKey
import com.maryamworld.app.ui.theme.C
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val numberKinds = setOf(QuizKind.COUNT, QuizKind.ADD, QuizKind.SUB, QuizKind.COMPARE, QuizKind.MULTIPLY)

/** One multiple-choice lesson of 5 questions with Maryam reacting to every answer. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuizScreen(vm: AppViewModel, child: Child, kind: QuizKind, level: Int, onExit: () -> Unit) {
    var game by remember { mutableIntStateOf(0) }
    // the child's own history decides which items come (reviews, new, easy wins) – read once per game
    val engine = remember(kind, level, child.age, game) {
        val stats = vm.progress.value.associate { it.skill to SkillStat(it.seen, it.correct, it.wrong, it.updatedAt) }
        QuizEngine(child.age, level, kotlin.random.Random.Default, stats, System.currentTimeMillis())
    }
    var round by remember(game) { mutableIntStateOf(0) }
    var q by remember(game) { mutableStateOf(engine.next(kind)) }
    var tries by remember(game) { mutableIntStateOf(0) }
    var wrong by remember(game) { mutableStateOf(setOf<String>()) }
    var solved by remember(game) { mutableStateOf<String?>(null) }
    var finished by remember(game) { mutableStateOf(false) }
    var earned by remember(game) { mutableIntStateOf(0) }
    val maryam = rememberMaryam(MaryamEvent.Question)
    val scope = rememberCoroutineScope()

    fun ask() = vm.speaker.say(q.say, q.sayLang) {
        val t = q.then
        if (t != null) vm.speaker.say(t, "ar") else q.sound?.let { vm.speaker.playSound(it) }
    }
    LaunchedEffect(q) { maryam.setBase(MaryamEvent.Question); delay(400); ask() }

    fun choose(o: Opt) {
        if (solved != null || finished || o.id in wrong) return
        if (o.id == q.answer) {
            solved = o.id
            vm.answer(q.skill, true, tries == 0)
            if (tries == 0) earned++
            maryam.react(MaryamEvent.Correct)
            vm.speaker.say(q.after ?: praise(child))
            val current = game
            scope.launch {
                delay(if (q.after != null) 3400 else 1800)
                if (current != game) return@launch
                if (round + 1 >= engine.rounds) {
                    finished = true
                    vm.lessonDone(lessonKey(kind, level))
                    maryam.setBase(MaryamEvent.Achievement)
                    maryam.react(MaryamEvent.LessonComplete)
                    vm.speaker.say(if (child.isGirl) "أنهيتِ الدرس! أنتِ رائعة" else "أنهيتَ الدرس! أنتَ رائع")
                } else {
                    round++; tries = 0; wrong = emptySet(); solved = null; q = engine.next(kind)
                }
            }
        } else {
            // only the first wrong tap of a question counts in the report (trying every card is not "weak")
            if (tries == 0) vm.answer(q.skill, false, false)
            tries++; wrong = wrong + o.id
            maryam.react(MaryamEvent.Wrong)
            vm.speaker.say(encourageAfterWrong(child.isGirl))
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp).testTag("quiz_screen"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (finished) {
            val msg = if (child.isGirl) "أنهيتِ الدرس يا ${child.name}!" else "أنهيتَ الدرس يا ${child.name}!"
            MaryamSays(msg, maryam.mood)
            Text(kind.title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center, modifier = Modifier.testTag("quiz_done"))
            Text("★ ★ ★", fontSize = 40.sp, color = C.Sun, fontWeight = FontWeight.Bold)
            // Children up to 5 cannot read the buttons: the next game starts by itself, and the
            // buttons are big pictures (▶ new game, 🔁 again, 🏠 back to the area).
            val young = child.age <= com.maryamworld.app.data.AgeGroup.A4_5
            var auto by remember(game) { mutableStateOf(young) }
            var left by remember(game) { mutableIntStateOf(AUTO_NEXT_SECONDS) }
            fun nextGame() { if (kind == QuizKind.DAILY) game++ else vm.continueTo(com.maryamworld.app.Screen.Quiz(QuizKind.DAILY)) }
            LaunchedEffect(game, auto) {
                if (!auto) return@LaunchedEffect
                delay(2600) // let Maryam finish her praise
                vm.speaker.say("هيا نلعب لعبة جديدة!")
                while (left > 0) { delay(1000); left-- }
                nextGame()
            }
            if (young) {
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    PictureButton("🏠", "رجوع", C.White, "quiz_exit") { auto = false; onExit() }
                    PictureButton("🔁", "العب مرة أخرى", C.Sun, "quiz_again") { auto = false; game++ }
                    PictureButton("▶", "لعبة جديدة", C.Coral, "quiz_next", big = true) { auto = false; nextGame() }
                }
                if (auto) Text("⏳ ${arDigits("$left")}", fontSize = 28.sp, color = C.Soft, modifier = Modifier.testTag("quiz_auto_next"))
            } else {
                BigButton("العب مرة أخرى 🔁", Modifier.widthIn(min = 240.dp), tag = "quiz_again") { game++ }
                BigButton("رجوع", Modifier.widthIn(min = 240.dp), color = C.White, textColor = C.Ink, tag = "quiz_exit", onClick = onExit)
            }
            return@Column
        }
        MaryamSays(if (kind in numberKinds) arDigits(q.prompt) else q.prompt, maryam.mood)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BigButton("🔊 اسمع", color = C.Sky, tag = "quiz_listen") { ask() }
            Text("${arDigits("${round + 1}")} / ${arDigits("${engine.rounds}")}", style = MaterialTheme.typography.titleMedium)
        }
        VisualView(q.visual)
        val textOnly = q.options.all { it.text != null && it.img == null && it.color == null && it.shape == null }
        val longText = textOnly && q.options.any { (it.text?.length ?: 0) > 3 }
        FlowRow(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            q.options.forEach { o ->
                val isAns = o.id == q.answer
                val state = when {
                    solved == o.id -> 1
                    o.id in wrong -> -1
                    else -> 0
                }
                OptionCard(
                    o, state, hint = isAns && tries >= 2 && solved == null, wide = longText, number = kind in numberKinds,
                    tag = if (isAns) "opt_ok" else "opt_no",
                ) { choose(o) }
            }
        }
    }
}

@Composable
private fun OptionCard(o: Opt, state: Int, hint: Boolean, wide: Boolean, number: Boolean, tag: String, onClick: () -> Unit) {
    val bg = when (state) { 1 -> C.Mint; -1 -> C.Peach.copy(alpha = .55f); else -> C.White }
    // bigger cards on tablets, so small fingers hit them easily
    val k = if (androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 600) 1.4f else 1f
    val src = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    Box(
        Modifier
            .squish(src)
            .then(if (wide) Modifier.fillMaxWidth() else Modifier.width(104.dp * k))
            .defaultMinSize(minHeight = 96.dp * k)
            .shadow(5.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(bg)
            .then(if (hint) Modifier.border(4.dp, C.Mint, RoundedCornerShape(24.dp)) else Modifier)
            .clickable(interactionSource = src, indication = androidx.compose.foundation.LocalIndication.current, onClickLabel = optName(o).ifBlank { null }, onClick = onClick)
            .testTag(tag)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        val ink = if (state == 1) C.White else C.Ink
        when {
            o.img != null -> Pic(o.img, 76.dp * k, description = picName(o.img))
            o.color != null -> ColorDot(o.color, 70.dp * k)
            o.shape != null -> ShapeView(o.shape, 74.dp * k)
            number -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(arDigits(o.text ?: ""), fontSize = 40.sp * k, fontWeight = FontWeight.Bold, color = ink)
                Text(o.text ?: "", fontSize = 16.sp, color = if (state == 1) C.White else C.Soft)
            }
            o.ltr -> CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(o.text ?: "", fontSize = if (wide) 20.sp else 38.sp * k, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = ink)
            }
            else -> Text(o.text ?: "", fontSize = if (wide) 20.sp else 38.sp * k, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = ink)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VisualView(v: Visual) {
    when (v) {
        Visual.None -> {}
        is Visual.Pic -> Pic(v.img, 160.dp)
        is Visual.Scene -> ScenePic(v.img)
        is Visual.Big -> Text(v.text, fontSize = if (v.text.length > 8) 44.sp else 72.sp, fontWeight = FontWeight.Bold, color = C.Blue, textAlign = TextAlign.Center)
        is Visual.PicText -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Pic(v.img, 110.dp)
            Text(v.text, fontSize = 52.sp, fontWeight = FontWeight.Bold, color = C.Blue)
        }
        is Visual.Apples -> Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            // a apples (+ b more) or a apples with the last b greyed out (they "went away")
            ItemsRow(v.a, v.img, fadeLast = if (v.op == '-') v.b else 0)
            if (v.op == '+') {
                Text("+", fontSize = 34.sp, fontWeight = FontWeight.Bold)
                ItemsRow(v.b, v.img, 0)
            }
        }
        is Visual.TwoGroups -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(v.a, v.b).forEach { n ->
                Box(Modifier.width(150.dp).clip(RoundedCornerShape(20.dp)).background(C.White).padding(8.dp)) { ItemsRow(n, v.img, 0, 26) }
            }
        }
        is Visual.Groups -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(v.groups) { ItemsRow(v.each, v.img, 0, 24) }
        }
        is Visual.Shadow -> Pic(v.img, 170.dp, colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(C.Ink))
        is Visual.Pattern -> FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.testTag("pattern_row"),
        ) {
            v.seq.forEach { o ->
                Box(Modifier.size(54.dp).clip(RoundedCornerShape(14.dp)).background(C.White), contentAlignment = Alignment.Center) {
                    when {
                        o.color != null -> ColorDot(o.color, 40.dp)
                        o.shape != null -> ShapeView(o.shape, 42.dp)
                    }
                }
            }
            Box(Modifier.size(54.dp).clip(RoundedCornerShape(14.dp)).background(C.Sun), contentAlignment = Alignment.Center) {
                Text("؟", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = C.Ink)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ItemsRow(n: Int, img: String, fadeLast: Int, size: Int = 40) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(n) { i ->
            Pic(img, size.dp, Modifier.alpha(if (i >= n - fadeLast) .2f else 1f))
        }
    }
}

/** The Arabic name of a picture, read aloud by TalkBack for children who use it. */
private val picNames: Map<String, String> by lazy { com.maryamworld.app.content.Content.books.values.flatMap { it.all }.associate { it.img to it.ar } }
private fun picName(img: String): String? = picNames[img]
/** What TalkBack says for a choice: its text, picture name, colour or shape. */
private fun optName(o: com.maryamworld.app.games.Opt): String =
    o.text ?: o.img?.let(::picName) ?: picNames[o.id] ?: o.shape?.ar ?: com.maryamworld.app.content.Content.books.values.flatMap { it.all }.firstOrNull { it.id == o.id }?.ar ?: ""

/** Seconds before the next game starts by itself for young children. */
const val AUTO_NEXT_SECONDS = 6

/** A big round picture button for children who cannot read yet. */
@Composable
private fun PictureButton(symbol: String, label: String, color: androidx.compose.ui.graphics.Color, tag: String, big: Boolean = false, onClick: () -> Unit) {
    val src = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    Box(
        Modifier.squish(src).size(if (big) 120.dp else 88.dp).shadow(6.dp, androidx.compose.foundation.shape.CircleShape)
            .clip(androidx.compose.foundation.shape.CircleShape).background(color)
            .clickable(interactionSource = src, indication = androidx.compose.foundation.LocalIndication.current, onClickLabel = label) {
                com.maryamworld.app.Sfx.play(com.maryamworld.app.Sfx.S.TAP); onClick()
            }
            .semantics { contentDescription = label }.testTag(tag),
        contentAlignment = Alignment.Center,
    ) { Text(symbol, fontSize = if (big) 56.sp else 40.sp, color = if (color == C.White) C.Ink else C.White) }
}
