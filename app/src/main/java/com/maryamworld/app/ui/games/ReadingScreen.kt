package com.maryamworld.app.ui.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maryamworld.app.AppViewModel
import com.maryamworld.app.Sfx
import com.maryamworld.app.content.Content
import com.maryamworld.app.content.Reading
import com.maryamworld.app.data.Child
import com.maryamworld.app.ui.common.Pic
import com.maryamworld.app.ui.common.praise
import com.maryamworld.app.ui.components.BigButton
import com.maryamworld.app.ui.components.MaryamSays
import com.maryamworld.app.ui.maryam.MaryamEvent
import com.maryamworld.app.ui.maryam.encourageAfterWrong
import com.maryamworld.app.ui.maryam.rememberMaryam
import com.maryamworld.app.ui.theme.C
import kotlinx.coroutines.delay

/** Questions in one round of a reading step. */
private const val ROUND = 5

/** One reading question: what is shown or heard, what to say, and the choices (the first is right before shuffling). */
private class ReadQ(val shown: String, val say: String, val choices: List<String>, val right: String, val pictures: Boolean, val letters: List<String> = emptyList())

private fun makeRound(level: Int): List<ReadQ> = when (level) {
    0 -> List(ROUND) {
        val i = Content.arLetters.indices.random(); val h = Content.Haraka.entries.random()
        val right = Content.syllable(i, h)
        // the same letter with another haraka, and another letter with the same haraka
        val others = listOf(Content.syllable(i, Content.Haraka.entries.filter { it != h }.random()),
            Content.syllable(Content.arLetters.indices.filter { it != i }.random(), h))
        ReadQ("", right, (others + right).shuffled(), right, pictures = false)
    }
    1 -> Reading.words.shuffled().take(ROUND).map { w ->
        val item = Content.books.values.flatMap { it.all }.first { it.id == w.itemId }
        val others = Reading.words.filter { it != w }.shuffled().take(2).map { it.itemId }
        ReadQ(w.text, item.ar, (others + w.itemId).shuffled(), w.itemId, pictures = true, letters = Reading.letters(w.text))
    }
    else -> Reading.sentences.shuffled().take(ROUND).map { s ->
        val others = Reading.sentences.filter { it.img != s.img }.shuffled().take(2).map { it.img }
        ReadQ(s.text, s.text, (others + s.img).shuffled(), s.img, pictures = true)
    }
}

/** The reading path: letter sounds → words → sentences → little stories, one step after another. */
@Composable
fun ReadingScreen(vm: AppViewModel, child: Child) {
    val progress by vm.progress.collectAsState()
    fun done(l: Int) = progress.any { it.skill == "lesson:READ_${l + 1}" }
    fun open(l: Int) = vm.unlockAll || l == 0 || done(l - 1)
    var level by remember { mutableIntStateOf(-1) } // -1 = the path itself

    when {
        level < 0 -> PathMap(child, ::done, ::open) { level = it }
        level < 3 -> ReadRound(vm, child, level, onNext = { level = if (level < 3) level + 1 else -1 }, onPath = { level = -1 })
        else -> Tales(vm, child) { level = -1 }
    }
}

@Composable
private fun PathMap(child: Child, done: (Int) -> Boolean, open: (Int) -> Boolean, onPick: (Int) -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp).testTag("reading_path"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        MaryamSays("هيا نتعلّم القراءة خطوة خطوة!", MaryamEvent.Explaining.mood)
        Reading.levels.forEachIndexed { i, name ->
            val ok = open(i)
            Row(
                Modifier.fillMaxWidth().widthIn(max = 560.dp).defaultMinSize(minHeight = 76.dp).clip(RoundedCornerShape(22.dp))
                    .background(if (ok) Color.White else Color(0xFFF0EEF5)).border(2.dp, if (done(i)) C.Mint else C.Line, RoundedCornerShape(22.dp))
                    .clickable(enabled = ok, onClickLabel = name) { onPick(i) }.padding(12.dp).testTag("read_level_$i"),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(listOf(C.Sky, C.Mint, C.Peach, C.Plum)[i].copy(alpha = .25f)), contentAlignment = Alignment.Center) {
                    Text(Reading.levelIcons[i], fontSize = 26.sp, color = C.Ink)
                }
                Column(Modifier.weight(1f)) {
                    Text("${i + 1}. $name", style = MaterialTheme.typography.titleMedium, color = C.Ink)
                    Text(when { done(i) -> "✓ أنجزتها"; ok -> "ابدأ"; else -> "🔒 أكمل الخطوة السابقة أولاً" }, style = MaterialTheme.typography.bodyMedium, color = C.Soft)
                }
            }
            if (i < 3) Box(Modifier.width(4.dp).height(14.dp).background(C.Line))
        }
    }
}

@Composable
private fun ReadRound(vm: AppViewModel, child: Child, level: Int, onNext: () -> Unit, onPath: () -> Unit) {
    var round by remember(level) { mutableIntStateOf(0) }
    val qs = remember(level, round) { makeRound(level) }
    var n by remember(level, round) { mutableIntStateOf(0) }
    var wrong by remember(level, round, n) { mutableStateOf(setOf<String>()) }
    var solved by remember(level, round, n) { mutableStateOf(false) }
    val maryam = rememberMaryam(MaryamEvent.Question)
    val q = qs.getOrNull(n)

    LaunchedEffect(level, round) { vm.speaker.say(Reading.prompts[level].text) }
    LaunchedEffect(level, round, n) {
        if (q == null) { vm.lessonDone("lesson:READ_${level + 1}"); maryam.react(MaryamEvent.LessonComplete); Sfx.play(Sfx.S.WIN); vm.speaker.say(praise(child)); return@LaunchedEffect }
        // syllables are heard; words and sentences the child reads first (🔊 helps)
        if (level == 0) { delay(if (n == 0) 2700 else 300); vm.speaker.say(q.say) }
    }
    LaunchedEffect(solved) { if (solved) { delay(1500); n++ } }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp).testTag("read_round"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MaryamSays(Reading.prompts[level].text, maryam.mood)
        if (q == null) {
            Text("⭐ ${Reading.levels[level]} ⭐", style = MaterialTheme.typography.headlineMedium, color = C.Head, textAlign = TextAlign.Center)
            if (level < 3) BigButton("▶ الخطوة التالية: ${Reading.levels[level + 1]}", Modifier.fillMaxWidth().widthIn(max = 480.dp), color = C.Plum, tag = "read_next_level") { onNext() }
            BigButton("🔁 مرة أخرى", Modifier.fillMaxWidth().widthIn(max = 480.dp), color = C.Mint, tag = "read_again") { round++ }
            BigButton("🗺️ طريق القراءة", Modifier.fillMaxWidth().widthIn(max = 480.dp), color = C.Sky, tag = "read_path") { onPath() }
            return@Column
        }
        Text("${n + 1} / $ROUND", color = C.Soft, style = MaterialTheme.typography.bodyMedium)
        // what to read (words and sentences); syllables are only heard
        if (q.shown.isNotEmpty()) {
            Box(
                Modifier.fillMaxWidth().widthIn(max = 560.dp).clip(RoundedCornerShape(24.dp)).background(Color.White)
                    .border(2.dp, C.Line, RoundedCornerShape(24.dp)).clickable(onClickLabel = "اسمع") { vm.speaker.say(q.say) }
                    .padding(18.dp).testTag("read_text"),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (q.letters.isNotEmpty()) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        q.letters.forEach { l ->
                            Box(Modifier.clip(RoundedCornerShape(12.dp)).background(C.Sky.copy(alpha = .15f)).padding(horizontal = 10.dp, vertical = 2.dp)) {
                                Text(l, fontSize = 30.sp, color = C.Ink)
                            }
                        }
                    }
                    Text(q.shown, fontSize = if (level == 1) 52.sp else 32.sp, lineHeight = if (level == 1) 70.sp else 50.sp, color = C.Head, textAlign = TextAlign.Center)
                }
            }
        }
        BigButton("🔊 اسمع", Modifier.widthIn(min = 160.dp), color = C.Sky, tag = "read_listen") { vm.speaker.say(q.say) }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            q.choices.forEach { c ->
                val isWrong = c in wrong
                val isRight = solved && c == q.right
                val label = if (q.pictures) Content.books.values.flatMap { it.all }.firstOrNull { it.id == c }?.ar ?: c else c
                Box(
                    Modifier.size(if (q.pictures) 104.dp else 96.dp).clip(RoundedCornerShape(22.dp))
                        .background(when { isRight -> C.Mint.copy(alpha = .3f); isWrong -> Color(0xFFF3F1F7); else -> Color.White })
                        .border(if (isRight) 4.dp else 2.dp, if (isRight) C.Mint else C.Line, RoundedCornerShape(22.dp))
                        .clickable(enabled = !solved && !isWrong, onClickLabel = label) {
                            if (c == q.right) {
                                solved = true; Sfx.play(Sfx.S.CORRECT); maryam.react(MaryamEvent.Correct)
                                vm.speaker.say(praise(child))
                            } else {
                                wrong = wrong + c; Sfx.play(Sfx.S.WRONG); maryam.react(MaryamEvent.Wrong)
                                vm.speaker.say(encourageAfterWrong(child.isGirl))
                            }
                        }.testTag(if (c == q.right) "read_right" else "read_choice").semantics { contentDescription = label },
                    contentAlignment = Alignment.Center,
                ) {
                    if (q.pictures) Pic(c, 80.dp) else Text(c, fontSize = 44.sp, color = if (isWrong) C.Soft else C.Ink)
                }
            }
        }
    }
}

@Composable
private fun Tales(vm: AppViewModel, child: Child, onPath: () -> Unit) {
    var tale by remember { mutableIntStateOf(-1) }
    var page by remember(tale) { mutableIntStateOf(0) }
    val maryam = rememberMaryam(MaryamEvent.Explaining)
    LaunchedEffect(Unit) { vm.speaker.say(Reading.prompts[3].text) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp).testTag("read_tales"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (tale < 0) {
            MaryamSays(Reading.prompts[3].text, maryam.mood)
            Reading.tales.forEachIndexed { i, t ->
                Row(
                    Modifier.fillMaxWidth().widthIn(max = 560.dp).clip(RoundedCornerShape(22.dp)).background(Color.White)
                        .border(2.dp, C.Line, RoundedCornerShape(22.dp)).clickable(onClickLabel = t.title) { tale = i }
                        .padding(10.dp).testTag("tale_${t.id}"),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Pic(t.lines[1].img, 56.dp)
                    Text(t.title, fontSize = 26.sp, color = C.Ink, modifier = Modifier.weight(1f))
                    Text("📖", fontSize = 26.sp)
                }
            }
            BigButton("🗺️ طريق القراءة", Modifier.fillMaxWidth().widthIn(max = 480.dp), color = C.Sky, tag = "read_path") { onPath() }
            return@Column
        }
        val t = Reading.tales[tale]
        val last = page >= t.lines.size
        LaunchedEffect(tale, page) {
            if (!last) { delay(500); vm.speaker.say(t.lines[page].text) }
            else { vm.lessonDone("lesson:READ_4"); maryam.react(MaryamEvent.LessonComplete); Sfx.play(Sfx.S.WIN); vm.speaker.say(praise(child)) }
        }
        Text(t.title, fontSize = 30.sp, color = C.Head)
        if (!last) {
            val l = t.lines[page]
            Box(Modifier.size(170.dp).clip(RoundedCornerShape(28.dp)).background(Color.White).border(2.dp, C.Line, RoundedCornerShape(28.dp)), contentAlignment = Alignment.Center) {
                Pic(l.img, 130.dp)
            }
            Box(
                Modifier.fillMaxWidth().widthIn(max = 560.dp).clip(RoundedCornerShape(24.dp)).background(Color.White)
                    .border(2.dp, C.Line, RoundedCornerShape(24.dp)).clickable(onClickLabel = "اسمع") { vm.speaker.say(l.text) }
                    .padding(18.dp).testTag("tale_text"),
                contentAlignment = Alignment.Center,
            ) { Text(l.text, fontSize = 36.sp, lineHeight = 56.sp, color = C.Ink, textAlign = TextAlign.Center) }
            Text("${page + 1} / ${t.lines.size}", color = C.Soft)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BigButton("🔊", Modifier.width(90.dp), color = C.Sky, tag = "tale_listen") { vm.speaker.say(l.text) }
                BigButton("التالي ◀", Modifier.width(170.dp), color = C.Plum, tag = "tale_next") { page++ }
            }
        } else {
            val p = remember(tale) { praise(child) }
            MaryamSays(p, maryam.mood)
            BigButton("📖 قصة أخرى", Modifier.fillMaxWidth().widthIn(max = 480.dp), color = C.Plum, tag = "tale_more") { tale = -1 }
            BigButton("🗺️ طريق القراءة", Modifier.fillMaxWidth().widthIn(max = 480.dp), color = C.Sky, tag = "read_path") { onPath() }
        }
        Spacer(Modifier.height(8.dp))
    }
}
