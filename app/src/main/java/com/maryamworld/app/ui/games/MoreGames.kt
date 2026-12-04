package com.maryamworld.app.ui.games

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maryamworld.app.AppViewModel
import com.maryamworld.app.content.Content
import com.maryamworld.app.data.AgeGroup
import com.maryamworld.app.data.Child
import com.maryamworld.app.ui.common.Pic
import com.maryamworld.app.ui.common.arDigits
import com.maryamworld.app.ui.common.praise
import com.maryamworld.app.ui.components.BigButton
import com.maryamworld.app.ui.components.MaryamSays
import com.maryamworld.app.ui.maryam.MaryamController
import com.maryamworld.app.ui.maryam.MaryamEvent
import com.maryamworld.app.ui.maryam.encourageAfterWrong
import com.maryamworld.app.ui.maryam.rememberMaryam
import com.maryamworld.app.ui.theme.C
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

/** End-of-lesson card shared by the games. */
@Composable
fun FinishCard(child: Child, title: String, maryam: MaryamController, onAgain: () -> Unit, onExit: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.testTag("game_done")) {
        MaryamSays(if (child.isGirl) "أحسنتِ يا ${child.name}! أنهيتِ اللعبة" else "أحسنتَ يا ${child.name}! أنهيتَ اللعبة", maryam.mood)
        Text(title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        Text("★ ★ ★", fontSize = 40.sp, color = C.Sun, fontWeight = FontWeight.Bold)
        BigButton("العب مرة أخرى 🔁", Modifier.widthIn(min = 240.dp), tag = "game_again", onClick = onAgain)
        BigButton("رجوع", Modifier.widthIn(min = 240.dp), color = C.White, textColor = C.Ink, tag = "game_exit", onClick = onExit)
    }
}

private fun finish(vm: AppViewModel, child: Child, maryam: MaryamController, skill: String) {
    vm.lessonDone(skill)
    maryam.setBase(MaryamEvent.Achievement)
    maryam.react(MaryamEvent.LessonComplete)
    vm.speaker.say(if (child.isGirl) "أنهيتِ اللعبة! أنتِ رائعة" else "أنهيتَ اللعبة! أنتَ رائع")
}

// ------------------------------------------------------------------ memory

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MemoryGame(vm: AppViewModel, child: Child, onExit: () -> Unit) {
    var game by remember { mutableIntStateOf(0) }
    val pairs = if (child.age == AgeGroup.A2_3) 3 else 6
    val cards = remember(game) { Content.animals.all.shuffled().take(pairs).let { (it + it).shuffled() } }
    val open = remember(game) { mutableStateListOf<Int>() }
    val found = remember(game) { mutableStateListOf<String>() }
    var busy by remember(game) { mutableStateOf(false) }
    val maryam = rememberMaryam(MaryamEvent.Question)
    val scope = rememberCoroutineScope()
    val done = found.size == pairs
    LaunchedEffect(game) { delay(300); vm.speaker.say("اقلب بطاقتين، وابحث عن الحيوانين المتشابهين") }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp).testTag("memory_screen"), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (done) { FinishCard(child, "لعبة الذاكرة", maryam, { game++ }, onExit); return@Column }
        MaryamSays("اقلب بطاقتين وابحث عن الحيوانين المتشابهين!", maryam.mood)
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            cards.forEachIndexed { i, a ->
                val up = i in open || a.id in found
                Box(
                    Modifier.width(96.dp).aspectRatio(.8f).shadow(4.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                        .background(if (a.id in found) C.Mint.copy(alpha = .25f) else if (up) C.White else C.Plum)
                        .clickable(enabled = !up && !busy) {
                            open.add(i); com.maryamworld.app.Sfx.play(com.maryamworld.app.Sfx.S.FLIP); vm.speaker.say(a.ar, key = a.id)
                            if (open.size == 2) {
                                busy = true
                                val (x, y) = open.toList()
                                scope.launch {
                                    delay(700)
                                    if (cards[x].id == cards[y].id) {
                                        found.add(cards[x].id); vm.answer("item:${cards[x].id}", true, true); maryam.react(MaryamEvent.Correct)
                                        if (found.size == pairs) finish(vm, child, maryam, "lesson:MEMORY")
                                    }
                                    delay(300); open.clear(); busy = false
                                }
                            }
                        }
                        .testTag("card_$i"),
                    contentAlignment = Alignment.Center,
                ) { if (up) Pic(a.img, 64.dp) else Text("?", fontSize = 40.sp, color = C.White, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

// ------------------------------------------------------------------ tap in order (numbers / spelling)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TapOrderGame(vm: AppViewModel, child: Child, numbers: Boolean, onExit: () -> Unit) {
    var game by remember { mutableIntStateOf(0) }
    var round by remember(game) { mutableIntStateOf(0) }
    val rounds = 4
    val maryam = rememberMaryam(MaryamEvent.Question)
    val enOk = child.age >= AgeGroup.A6_8
    val words = remember(game) { Content.spellWords.filter { !it.en || enOk }.shuffled() }
    // target sequence and the tiles shown
    val target: List<String> = remember(game, round) {
        if (numbers) {
            val n = if (child.age == AgeGroup.A2_3) 3 else if (child.age == AgeGroup.A4_5) 5 else 6
            val start = if (child.age >= AgeGroup.A6_8) Random.nextInt(1, 15) else 1
            (start until start + n).map { "$it" }
        } else words[round % words.size].letters
    }
    val word = if (numbers) null else words[round % words.size]
    val tiles = remember(game, round) { target.mapIndexed { i, t -> i to t }.shuffled() }
    val placed = remember(game, round) { mutableStateListOf<Int>() }
    var shake by remember(game, round) { mutableStateOf(-1) }
    var finished by remember(game) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val prompt = if (numbers) "رتّب الأرقام من الأصغر إلى الأكبر" else "رتّب الحروف لتكتب كلمة: ${word?.word}"
    LaunchedEffect(game, round) { maryam.setBase(MaryamEvent.Question); delay(300); vm.speaker.say(if (numbers) prompt else "رتّب الحروف لتكتب كلمة ${word?.word}") }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp).testTag("order_screen"), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (finished) { FinishCard(child, if (numbers) "رتّب الأرقام" else "رتّب الحروف", maryam, { game++ }, onExit); return@Column }
        MaryamSays(prompt, maryam.mood)
        if (word != null) Pic(word.img, 110.dp)
        val dir = if (numbers || word?.en == true) LayoutDirection.Ltr else LayoutDirection.Rtl
        CompositionLocalProvider(LocalLayoutDirection provides dir) {
            // answer slots
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                target.forEachIndexed { i, t ->
                    Box(Modifier.size(58.dp).clip(RoundedCornerShape(16.dp)).background(if (i < placed.size) C.Mint else C.White).border(2.dp, C.Mint.copy(alpha = .5f), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                        if (i < placed.size) Text(if (numbers) arDigits(t) else t, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = C.White)
                    }
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                tiles.forEach { (idx, t) ->
                    val used = idx in placed
                    Box(
                        Modifier.size(72.dp).graphicsLayer { translationX = if (shake == idx) 12f else 0f }
                            .shadow(if (used) 0.dp else 4.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                            .background(if (used) C.White.copy(alpha = .3f) else C.Sun)
                            .clickable(enabled = !used) {
                                val need = placed.size
                                // letters can repeat (e.g. باب): any tile with the same letter is right
                                if (t == target[need]) {
                                    placed.add(idx); vm.speaker.say(if (numbers) Content.arNumberNames.getOrElse(t.toInt()) { t } else t, if (word?.en == true) "en" else "ar")
                                    if (placed.size == target.size) {
                                        vm.answer(if (numbers) "math:order" else "spell:${word?.word}", true, true)
                                        maryam.react(MaryamEvent.Correct)
                                        scope.launch {
                                            delay(900); vm.speaker.say(praise(child)); delay(1300)
                                            if (round + 1 >= rounds) { finished = true; finish(vm, child, maryam, if (numbers) "lesson:ORDER_NUMBERS" else "lesson:SPELL") } else round++
                                        }
                                    }
                                } else {
                                    shake = idx; vm.answer(if (numbers) "math:order" else "spell:${word?.word}", false, false)
                                    maryam.react(MaryamEvent.Wrong); vm.speaker.say(encourageAfterWrong(child.isGirl))
                                    scope.launch { delay(350); shake = -1 }
                                }
                            }
                            .testTag("tile_${target.indexOf(t)}_$idx"),
                        contentAlignment = Alignment.Center,
                    ) { if (!used) Text(if (numbers) arDigits(t) else t, fontSize = 34.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
        Text("${arDigits("${round + 1}")} / ${arDigits("$rounds")}", style = MaterialTheme.typography.titleMedium)
    }
}

// ------------------------------------------------------------------ moving letters

@Composable
fun MovingLettersGame(vm: AppViewModel, child: Child, onExit: () -> Unit) {
    var game by remember { mutableIntStateOf(0) }
    var round by remember(game) { mutableIntStateOf(0) }
    val rounds = 5
    val ar = child.age < AgeGroup.A6_8 || Random.nextBoolean()
    val pool = if (ar) Content.arLetters else Content.enLetters
    val target = remember(game, round) { pool.random() }
    val bubbles = remember(game, round) { (listOf(target) + pool.filter { it != target }.shuffled().take(4)).shuffled() }
    var finished by remember(game) { mutableStateOf(false) }
    var locked by remember(game, round) { mutableStateOf(false) }
    val maryam = rememberMaryam(MaryamEvent.Question)
    val scope = rememberCoroutineScope()
    val ask = if (ar) "اضغط على حرف ${target.name}" else "Tap the letter ${target.char}"
    LaunchedEffect(game, round) { maryam.setBase(MaryamEvent.Question); delay(300); vm.speaker.say(ask, if (ar) "ar" else "en") }
    val t = rememberInfiniteTransition(label = "float")
    val phase by t.animateFloat(0f, 1f, infiniteRepeatable(tween(2600), RepeatMode.Reverse), label = "p")

    Column(Modifier.fillMaxSize().padding(14.dp).testTag("moving_screen"), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (finished) { FinishCard(child, "الحروف المتحركة", maryam, { game++ }, onExit); return@Column }
        MaryamSays(ask, maryam.mood)
        BigButton("🔊 اسمع", color = C.Sky, tag = "moving_listen") { vm.speaker.say(ask, if (ar) "ar" else "en") }
        BoxWithConstraints(Modifier.fillMaxWidth().height(360.dp).clip(RoundedCornerShape(28.dp)).background(C.Sky.copy(alpha = .18f))) {
            val w = maxWidth; val h = maxHeight
            bubbles.forEachIndexed { i, b ->
                val col = (i + .5f) / bubbles.size
                val wave = if (i % 2 == 0) phase else 1f - phase
                val spread = listOf(.05f, .55f, .3f, .8f, .15f)[i % 5]
                val y = h * (.06f + .66f * ((wave * .5f + spread) % 1f))
                Box(
                    Modifier.offset(x = w * col - 38.dp, y = y).size(76.dp).shadow(4.dp, CircleShape).clip(CircleShape)
                        .background(listOf(C.Coral, C.Sun, C.Mint, C.Plum, C.Blue)[i % 5])
                        .clickable(enabled = !locked) {
                            if (b == target) {
                                locked = true; vm.answer(if (ar) "ar:${b.char}" else "en:${b.char}", true, true); maryam.react(MaryamEvent.Correct); vm.speaker.say(praise(child))
                                scope.launch { delay(1500); if (round + 1 >= rounds) { finished = true; finish(vm, child, maryam, "lesson:MOVING_LETTERS") } else round++ }
                            } else {
                                vm.answer(if (ar) "ar:${target.char}" else "en:${target.char}", false, false); maryam.react(MaryamEvent.Wrong); vm.speaker.say(encourageAfterWrong(child.isGirl))
                            }
                        }
                        .testTag(if (b == target) "bubble_ok" else "bubble_no"),
                    contentAlignment = Alignment.Center,
                ) { Text(b.char, fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color.White) }
            }
        }
    }
}

// ------------------------------------------------------------------ help mama: drag to the right place

@Composable
fun DragGame(vm: AppViewModel, child: Child, taskId: String, onExit: () -> Unit) {
    val task = Content.tasks.first { it.id == taskId }
    var game by remember { mutableIntStateOf(0) }
    val placed = remember(game) { mutableStateListOf<String>() }
    val offsets = remember(game) { mutableStateMapOf<String, Offset>() }
    var finished by remember(game) { mutableStateOf(false) }
    val maryam = rememberMaryam(MaryamEvent.Explaining)
    val ask = "${child.name}، هل ${if (child.isGirl) "تساعدين" else "تساعد"} ماما في ${task.ask}؟ اسحب كل شيء إلى ${task.targetName}"
    LaunchedEffect(game) { delay(300); vm.speaker.say(ask) }
    val density = LocalDensity.current

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp).testTag("drag_screen"), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (finished) {
            FinishCard(child, "شكراً يا ${child.name}! ${if (child.isGirl) "أنتِ بطلة" else "أنتَ بطل"} العائلة 💖", maryam, { game++ }, onExit); return@Column
        }
        MaryamSays(ask, maryam.mood)
        BoxWithConstraints(Modifier.fillMaxWidth().height(430.dp).clip(RoundedCornerShape(28.dp)).background(Color(0xFFFFE8D2)).testTag("drag_room")) {
            val wPx = with(density) { maxWidth.toPx() }; val hPx = with(density) { maxHeight.toPx() }
            val item = with(density) { 70.dp.toPx() }
            val tw = with(density) { 150.dp.toPx() }; val th = with(density) { 120.dp.toPx() }
            val tx = (wPx - tw) / 2; val ty = hPx - th - with(density) { 14.dp.toPx() }
            // target
            Box(
                Modifier.offset { IntOffset(tx.roundToInt(), ty.roundToInt()) }.size(150.dp, 120.dp).clip(RoundedCornerShape(26.dp)).background(C.Sky).testTag("drag_target"),
                contentAlignment = Alignment.Center,
            ) { Column(horizontalAlignment = Alignment.CenterHorizontally) { Pic(task.target, 64.dp); Text(task.targetName, color = Color.White, fontWeight = FontWeight.Bold) } }
            // items: start positions on a loose grid in the upper part
            task.items.forEachIndexed { i, id ->
                if (id in placed) return@forEachIndexed
                val cols = 3
                val start = Offset(
                    x = (wPx - item) * ((i % cols) + .5f) / cols - item * .0f,
                    y = (hPx - th - item * 1.6f) * ((i / cols) + .3f) / 2f,
                )
                val pos = offsets[id] ?: start
                Box(
                    Modifier.offset { IntOffset(pos.x.roundToInt(), pos.y.roundToInt()) }.size(70.dp)
                        .pointerInput(id, game) {
                            detectDragGestures(
                                onDrag = { change, d -> change.consume(); offsets[id] = (offsets[id] ?: start) + d },
                                onDragEnd = {
                                    val p = offsets[id] ?: start
                                    val cx = p.x + item / 2; val cy = p.y + item / 2
                                    if (cx in tx..(tx + tw) && cy in (ty - item * .3f)..(ty + th)) {
                                        placed.add(id); vm.seen("help:${task.id}:$id"); maryam.react(MaryamEvent.Correct)
                                        vm.speaker.say(if (placed.size == task.items.size) "شكراً يا ${child.name}! ${if (child.isGirl) "أنتِ بطلة" else "أنتَ بطل"} العائلة" else praise(child))
                                        if (placed.size == task.items.size) { finished = true; finish(vm, child, maryam, "help:${task.id}") }
                                    }
                                },
                            )
                        }
                        .testTag("drag_item_$i"),
                    contentAlignment = Alignment.Center,
                ) { Pic(id, 62.dp) }
            }
        }
        Text("بقي ${arDigits("${task.items.size - placed.size}")}", style = MaterialTheme.typography.titleMedium)
        Text("مهام آمنة فقط: لا نار ولا سكاكين ولا كهرباء ولا منظفات.", style = MaterialTheme.typography.bodySmall)
    }
}

// ------------------------------------------------------------------ spot the difference

/** One round: the first picture's cells and the indexes that are different in the second one. */
data class SpotRound(val first: List<String>, val second: List<String>, val diffs: Set<Int>)

/** Size of the pictures and how many differences, by age: 4 cells/1, 6 cells/2, 9 cells/3. */
fun spotSize(age: AgeGroup): Pair<Int, Int> = when (age) {
    AgeGroup.A2_3 -> 4 to 1
    AgeGroup.A4_5 -> 6 to 2
    else -> 9 to 3
}

/** Pictures the game may use: animals, things and plants that have a real picture (colour swatches are left out). */
fun spotPool(): List<String> =
    (Content.animals.all + Content.books.getValue("home").all + Content.books.getValue("plants").all).filter { it.color == null }.map { it.img }.distinct()

/** Builds a round from a pool of picture names; the changed cells always get a picture not used elsewhere. */
fun makeSpotRound(pool: List<String>, cells: Int, diffs: Int, rnd: Random = Random.Default): SpotRound {
    val picked = pool.distinct().shuffled(rnd)
    val first = picked.take(cells)
    val spare = picked.drop(cells).take(diffs)
    val at = (0 until cells).shuffled(rnd).take(diffs)
    val second = first.toMutableList()
    at.forEachIndexed { k, i -> second[i] = spare[k] }
    return SpotRound(first, second, at.toSet())
}

@Composable
fun SpotDifferenceGame(vm: AppViewModel, child: Child, onExit: () -> Unit) {
    var game by remember { mutableIntStateOf(0) }
    var round by remember(game) { mutableIntStateOf(0) }
    val rounds = 3
    val (cells, diffCount) = spotSize(child.age)
    val pool = remember { spotPool() }
    val r = remember(game, round) { makeSpotRound(pool, cells, diffCount) }
    val found = remember(game, round) { mutableStateListOf<Int>() }
    var wrongTaps by remember(game, round) { mutableIntStateOf(0) }
    var finished by remember(game) { mutableStateOf(false) }
    val maryam = rememberMaryam(MaryamEvent.Question)
    val scope = rememberCoroutineScope()
    val intro = "ابحث عن الأشياء المختلفة بين الصورتين"
    LaunchedEffect(game, round) { maryam.setBase(MaryamEvent.Question); delay(300); vm.speaker.say(intro) }

    fun tap(i: Int) {
        if (i in found || finished) return
        if (i in r.diffs) {
            found.add(i)
            vm.answer("game:spot", true, wrongTaps == 0)
            maryam.react(MaryamEvent.Correct)
            vm.speaker.say(r.second[i].let { img -> (Content.books.values.flatMap { it.all }.firstOrNull { it.img == img }?.ar) ?: praise(child) })
            if (found.size == r.diffs.size) scope.launch {
                delay(1200)
                vm.speaker.say(praise(child)); delay(1300)
                if (round + 1 >= rounds) { finished = true; finish(vm, child, maryam, "lesson:SPOTDIFF") } else round++
            }
        } else {
            wrongTaps++
            vm.answer("game:spot", false, false)
            maryam.react(MaryamEvent.Wrong)
            vm.speaker.say(encourageAfterWrong(child.isGirl))
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp).testTag("spot_screen"), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (finished) { FinishCard(child, "اكتشف الاختلاف", maryam, { game++ }, onExit); return@Column }
        MaryamSays("$intro! (${arDigits("${found.size}")} من ${arDigits("${r.diffs.size}")})", maryam.mood)
        Text("الجولة ${arDigits("${round + 1}")} من ${arDigits("${rounds}")}", style = MaterialTheme.typography.bodyLarge, color = C.Ink)
        val cols = if (cells == 6) 3 else if (cells == 4) 2 else 3
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val wide = maxWidth > 600.dp
            val panel: @Composable (List<String>, String) -> Unit = { pics, tag ->
                Column(
                    Modifier.shadow(4.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp)).background(C.White).padding(10.dp).testTag(tag),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    pics.chunked(cols).forEachIndexed { row, line ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            line.forEachIndexed { c, img ->
                                val i = row * cols + c
                                val hit = i in found
                                Box(
                                    Modifier.size(if (cells == 9) 84.dp else 100.dp).clip(RoundedCornerShape(16.dp))
                                        .background(if (hit) C.Mint.copy(alpha = .22f) else C.Sky.copy(alpha = .08f))
                                        .border(if (hit) 4.dp else 0.dp, if (hit) C.Mint else Color.Transparent, RoundedCornerShape(16.dp))
                                        .clickable(onClickLabel = "اختر هذه الصورة") { tap(i) }
                                        .testTag("${tag}_$i"),
                                    contentAlignment = Alignment.Center,
                                ) { Pic(img, if (cells == 9) 60.dp else 72.dp, description = picNameOf(img)) }
                            }
                        }
                    }
                }
            }
            if (wide) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally)) {
                panel(r.first, "spot_a"); panel(r.second, "spot_b")
            } else Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                panel(r.first, "spot_a"); panel(r.second, "spot_b")
            }
        }
    }
}

/** The Arabic name of a picture, for TalkBack. */
private val picNamesAll: Map<String, String> by lazy { Content.books.values.flatMap { it.all }.associate { it.img to it.ar } }
private fun picNameOf(img: String): String = picNamesAll[img] ?: "صورة"
