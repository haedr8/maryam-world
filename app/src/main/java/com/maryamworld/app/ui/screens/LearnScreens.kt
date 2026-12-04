package com.maryamworld.app.ui.screens

import android.graphics.Bitmap
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import com.maryamworld.app.AppViewModel
import com.maryamworld.app.R
import com.maryamworld.app.content.Book
import com.maryamworld.app.content.Content
import com.maryamworld.app.content.Item
import com.maryamworld.app.data.Child
import com.maryamworld.app.data.Mastery
import com.maryamworld.app.ui.common.ColorDot
import com.maryamworld.app.ui.common.Pic
import com.maryamworld.app.ui.common.arDigits
import com.maryamworld.app.ui.common.praise
import com.maryamworld.app.ui.components.BigButton
import com.maryamworld.app.ui.components.Chip
import com.maryamworld.app.ui.components.MaryamSays
import com.maryamworld.app.ui.maryam.MaryamEvent
import com.maryamworld.app.ui.maryam.encourageAfterWrong
import com.maryamworld.app.ui.maryam.rememberMaryam
import com.maryamworld.app.ui.theme.C
import kotlinx.coroutines.delay

/** Skill key for seeing an item in a book. */
fun itemSkill(i: Item) = "item:${i.id}"

@Composable
private fun ItemTile(i: Item, done: Boolean, tag: String, onClick: () -> Unit) {
    Column(
        Modifier.width(104.dp).shadow(4.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).background(C.White)
            .clickable(onClick = onClick).testTag(tag).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box {
            if (i.color != null) ColorDot(i.color, 60.dp) else Pic(i.img, 64.dp)
            if (done) Text("★", color = C.Sun, fontSize = 18.sp, modifier = Modifier.align(Alignment.TopStart))
        }
        Text(i.ar, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, maxLines = 4)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(i.en, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, maxLines = 1)
        }
    }
}

/** A picture book: category chips + a grid of items. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookScreen(vm: AppViewModel, book: Book, onItem: (Int, Int) -> Unit) {
    var cat by remember(book.id) { mutableIntStateOf(0) }
    val progress by vm.progress.collectAsState()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp).testTag("book_${book.id}"), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MaryamSays("اضغط على أي صورة لنتعرّف عليها!", MaryamEvent.Explaining.mood)
        if (book.categories.size > 1) FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            book.categories.forEachIndexed { i, c -> Chip(c.title, i == cat, "cat_$i") { cat = i } }
        }
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            book.categories[cat].items.forEachIndexed { idx, it ->
                ItemTile(it, Mastery.learned(progress.firstOrNull { p -> p.skill == itemSkill(it) }), "item_$idx") { onItem(cat, idx) }
            }
        }
    }
}

/** One item: big picture, Arabic + English names, a button for each language, and a fun fact. */
@Composable
fun ItemScreen(vm: AppViewModel, child: Child, book: Book, catIndex: Int, index: Int, onMove: (Int) -> Unit) {
    val items = book.categories[catIndex].items
    val it = items[index]
    val firstTime = remember(it.id) { vm.progressOf(itemSkill(it)) == null }
    val maryam = rememberMaryam(MaryamEvent.Explaining)
    LaunchedEffect(it.id) {
        vm.seen(itemSkill(it))
        if (firstTime) maryam.react(MaryamEvent.Discovery)
        delay(300)
        // name first, then the animal's real sound (lion → roar)
        vm.speaker.say(it.ar, "ar", key = it.id) { if (vm.speaker.hasSound(it.id)) vm.speaker.playSound(it.id) }
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).testTag("item_screen"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        MaryamSays(if (firstTime) "شيء جديد! هذا ${it.ar}" else "هذا ${it.ar}، هل تتذكره؟", maryam.mood)
        Box(Modifier.shadow(6.dp, RoundedCornerShape(30.dp)).clip(RoundedCornerShape(30.dp)).background(C.White).padding(20.dp)) {
            if (it.color != null) ColorDot(it.color, 160.dp) else Pic(it.img, 180.dp, description = it.ar)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(it.ar, fontSize = 34.sp, fontWeight = FontWeight.Bold, modifier = Modifier.testTag("item_ar"))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(it.en, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = C.Blue, modifier = Modifier.testTag("item_en"))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BigButton("🔊 عربي", color = C.Coral, tag = "say_ar") { vm.speaker.say(it.ar, "ar", key = it.id) }
            BigButton("🔊 English", color = C.Sky, tag = "say_en") { vm.speaker.say(it.en, "en", key = it.id) }
        }
        if (vm.speaker.hasSound(it.id)) BigButton("🐾 اسمع صوته", color = C.Mint, tag = "animal_sound") { vm.speaker.playSound(it.id) }
        if (it.fact != null) Text(
            "💡 ${it.fact}", style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(C.Sun.copy(alpha = .25f)).padding(14.dp),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BigButton("→ السابق", color = C.White, textColor = C.Ink, tag = "prev") { onMove((index - 1 + items.size) % items.size) }
            BigButton("التالي ←", color = C.White, textColor = C.Ink, tag = "next") { onMove((index + 1) % items.size) }
        }
    }
}

// ---------------------------------------------------------------- letters

fun letterSkill(lang: String, ch: String) = "$lang:$ch"
fun writeSkill(lang: String, ch: String) = "${lang}Write:$ch"

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LettersScreen(vm: AppViewModel, lang: String, onLetter: (Int) -> Unit) {
    val list = if (lang == "ar") Content.arLetters else Content.enLetters
    val progress by vm.progress.collectAsState()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp).testTag("letters_$lang"), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MaryamSays(if (lang == "ar") "هيا نتعلم حرفاً جديداً!" else "Let's learn a new letter!", MaryamEvent.Explaining.mood)
        CompositionLocalProvider(LocalLayoutDirection provides if (lang == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr) {
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                list.forEachIndexed { i, l ->
                    val p = progress.firstOrNull { it.skill == letterSkill(lang, l.char) }
                    Box(
                        Modifier.size(78.dp).shadow(4.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp))
                            .background(if (Mastery.mastered(p)) C.Mint.copy(alpha = .25f) else C.White)
                            .clickable { onLetter(i) }.testTag("letter_$i"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(if (lang == "ar") l.char else "${l.char}${l.char.lowercase()}", fontSize = if (lang == "ar") 38.sp else 30.sp, fontWeight = FontWeight.Bold)
                        if (Mastery.learned(p)) Text("★", color = C.Sun, fontSize = 14.sp, modifier = Modifier.align(Alignment.TopStart).padding(6.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun LetterScreen(vm: AppViewModel, child: Child, lang: String, index: Int, onMove: (Int) -> Unit) {
    val list = if (lang == "ar") Content.arLetters else Content.enLetters
    val l = list[index]
    val maryam = rememberMaryam(MaryamEvent.Explaining)
    val say = com.maryamworld.app.content.VoiceLines.letterSay(lang, l)
    LaunchedEffect(l.char) { vm.seen(letterSkill(lang, l.char)); delay(300); vm.speaker.say(say, lang, key = com.maryamworld.app.content.VoiceLines.letterKey(lang, index)) }
    var result by remember(l.char) { mutableStateOf<Boolean?>(null) }
    val canWrite = child.age != com.maryamworld.app.data.AgeGroup.A2_3

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp).testTag("letter_screen"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MaryamSays(if (lang == "ar") "هذا حرف ${l.name}، مثل ${l.word}" else "This is ${l.char}, like ${l.word}", maryam.mood)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                if (lang == "ar") Text(l.char, fontSize = 96.sp, fontWeight = FontWeight.Bold, color = C.Blue)
                else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(l.char, fontSize = 88.sp, fontWeight = FontWeight.Bold, color = C.Blue); Text("Capital", style = MaterialTheme.typography.bodySmall) }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) { Text(l.char.lowercase(), fontSize = 88.sp, fontWeight = FontWeight.Bold, color = C.Coral); Text("small", style = MaterialTheme.typography.bodySmall) }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) { Pic(l.img, 84.dp); Text(l.word, style = MaterialTheme.typography.titleMedium) }
            }
        }
        BigButton("🔊 استمع", color = C.Coral, tag = "say_letter") { vm.speaker.say(say, lang, key = com.maryamworld.app.content.VoiceLines.letterKey(lang, index)) }
        if (lang == "ar") LetterSounds(vm, index)
        if (canWrite) {
            Text("✍️ اكتب الحرف بإصبعك", style = MaterialTheme.typography.titleLarge)
            Tracer(l.char, result, onResult = { ok ->
                result = ok
                vm.answer(writeSkill(lang, l.char), ok, true)
                if (ok) { maryam.react(MaryamEvent.Achievement); vm.speaker.say(praise(child)) }
                else { maryam.react(MaryamEvent.Wrong); vm.speaker.say(encourageAfterWrong(child.isGirl)) }
            }, onClear = { result = null })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            BigButton("→ السابق", color = C.White, textColor = C.Ink, tag = "prev") { onMove((index - 1 + list.size) % list.size) }
            BigButton("التالي ←", color = C.White, textColor = C.Ink, tag = "next") { onMove((index + 1) % list.size) }
        }
    }
}

/** The letter's sound with fatha, kasra and damma (tap to hear), and its shapes in a word. */
@Composable
private fun LetterSounds(vm: AppViewModel, index: Int) {
    val l = Content.arLetters[index]
    Text("🎵 صوت الحرف", style = MaterialTheme.typography.titleLarge)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Content.Haraka.entries.forEach { h ->
            val syl = Content.syllable(index, h)
            Column(
                Modifier.shadow(3.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(C.White)
                    .clickable(onClickLabel = "اسمع ${h.ar}") { vm.speaker.say(syl, "ar") }
                    .padding(horizontal = 18.dp, vertical = 8.dp).testTag("haraka_${h.code}")
                    .semantics { contentDescription = "${l.name} ${h.ar}" },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(syl, fontSize = 52.sp, fontWeight = FontWeight.Bold, color = C.Blue)
                Text(h.ar, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
    Text("شكل الحرف في الكلمة", style = MaterialTheme.typography.titleMedium)
    val forms = Content.letterForms(l.char)
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf("أول الكلمة", "وسط الكلمة", "آخر الكلمة").forEachIndexed { i, label ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(forms[i], fontSize = 40.sp, fontWeight = FontWeight.Bold, color = C.Coral)
                Text(label, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

/**
 * Finger-writing pad. The letter is drawn faintly; the child writes over it.
 * "انتهيت" checks that most of the letter is covered and most of the ink is on the letter.
 */
@Composable
private fun Tracer(ch: String, result: Boolean?, onResult: (Boolean) -> Unit, onClear: () -> Unit) {
    val ctx = LocalContext.current
    val typeface = remember { runCatching { ResourcesCompat.getFont(ctx, R.font.baloo_bhaijaan2) }.getOrNull() ?: Typeface.DEFAULT_BOLD }
    val strokes = remember(ch) { mutableStateListOf<List<Offset>>() }
    var current by remember(ch) { mutableStateOf<List<Offset>>(emptyList()) }
    var sizePx by remember { mutableIntStateOf(0) }

    Box(Modifier.widthIn(max = 360.dp).fillMaxWidth().aspectRatio(1f)) {
        Canvas(
            Modifier.fillMaxSize().shadow(5.dp, RoundedCornerShape(28.dp)).clip(RoundedCornerShape(28.dp)).background(C.White)
                .testTag("trace_pad")
                .pointerInput(ch) {
                    detectDragGestures(
                        onDragStart = { current = listOf(it) },
                        onDrag = { change, _ -> change.consume(); current = current + change.position },
                        onDragEnd = { if (current.size > 1) strokes.add(current); current = emptyList() },
                        onDragCancel = { if (current.size > 1) strokes.add(current); current = emptyList() },
                    )
                },
        ) {
            sizePx = size.width.toInt()
            drawIntoCanvas { c ->
                val (p, x, y) = letterPaint(ch, size.width, typeface)
                p.color = 0xFFF1E9DC.toInt(); p.style = Paint.Style.FILL
                c.nativeCanvas.drawText(ch, x, y, p)
                p.color = 0xFFC9B9A3.toInt(); p.style = Paint.Style.STROKE; p.strokeWidth = size.width * .006f
                p.pathEffect = DashPathEffect(floatArrayOf(size.width * .02f, size.width * .025f), 0f)
                c.nativeCanvas.drawText(ch, x, y, p)
            }
            val ink = if (result == true) C.Mint else C.Coral
            (strokes + listOf(current)).filter { it.size > 1 }.forEach { s ->
                val path = Path().apply { moveTo(s[0].x, s[0].y); s.drop(1).forEach { lineTo(it.x, it.y) } }
                drawPath(path, ink, style = Stroke(width = size.width * .085f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
    }
    when (result) {
        true -> Text("✔ أحسنت! كتابة جميلة", color = C.Mint, style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("trace_ok"))
        false -> Text("حاول أن تمرّ على كل الحرف 🙂", color = C.Peach, style = MaterialTheme.typography.titleMedium, modifier = Modifier.testTag("trace_try"))
        null -> {}
    }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        BigButton("🧽 امسح", color = C.White, textColor = C.Ink, tag = "trace_clear") { strokes.clear(); onClear() }
        BigButton("✔️ انتهيت", color = C.Mint, tag = "trace_check", enabled = strokes.isNotEmpty()) {
            onResult(checkTrace(ch, sizePx, typeface, strokes))
        }
    }
}

private fun letterPaint(ch: String, w: Float, tf: Typeface): Triple<Paint, Float, Float> {
    val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = tf; textSize = w * .62f; textAlign = Paint.Align.CENTER; isFakeBoldText = true }
    val b = Rect(); p.getTextBounds(ch, 0, ch.length, b)
    val y = w / 2f - b.exactCenterY()
    return Triple(p, w / 2f, y)
}

/** Pure check on bitmaps: coverage of the letter > 50 % and ink on the letter > 40 %. */
fun checkTrace(ch: String, size: Int, tf: Typeface, strokes: List<List<Offset>>): Boolean {
    if (size <= 0 || strokes.isEmpty()) return false
    val s = size.coerceAtMost(400); val k = s.toFloat() / size
    val mask = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
    val ink = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888)
    try {
        val (p, x, y) = letterPaint(ch, s.toFloat(), tf)
        android.graphics.Canvas(mask).drawText(ch, x, y, p)
        val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = s * .085f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
        val c = android.graphics.Canvas(ink)
        strokes.forEach { st ->
            val path = android.graphics.Path(); path.moveTo(st[0].x * k, st[0].y * k); st.drop(1).forEach { path.lineTo(it.x * k, it.y * k) }
            c.drawPath(path, sp)
        }
        var letter = 0; var covered = 0; var inked = 0; var onLetter = 0
        val step = 3
        var yy = 0
        while (yy < s) {
            var xx = 0
            while (xx < s) {
                val inL = (mask.getPixel(xx, yy) ushr 24) > 100
                val inI = (ink.getPixel(xx, yy) ushr 24) > 100
                if (inL) { letter++; if (inI) covered++ }
                if (inI) { inked++; if (inL) onLetter++ }
                xx += step
            }
            yy += step
        }
        if (letter == 0 || inked == 0) return false
        return covered.toFloat() / letter > .5f && onLetter.toFloat() / inked > .4f
    } finally { mask.recycle(); ink.recycle() }
}

// ---------------------------------------------------------------- numbers

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NumbersScreen(vm: AppViewModel, child: Child) {
    val max = if (child.age == com.maryamworld.app.data.AgeGroup.A2_3) 10 else 20
    var sel by remember { mutableIntStateOf(1) }
    LaunchedEffect(sel) { vm.seen("num:$sel"); delay(200); vm.speaker.say(Content.arNumberNames[sel], "ar", key = "num_$sel") }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp).testTag("numbers_screen"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MaryamSays("اضغط على رقم لتسمعه وتعدّه!", MaryamEvent.Explaining.mood)
        Column(
            Modifier.fillMaxWidth().shadow(5.dp, RoundedCornerShape(28.dp)).clip(RoundedCornerShape(28.dp)).background(C.White).padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("${arDigits("$sel")}  =  $sel", fontSize = 56.sp, fontWeight = FontWeight.Bold, color = C.Blue, modifier = Modifier.testTag("num_big"))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)) { repeat(sel) { Pic("star", 30.dp) } }
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                Text(Content.arNumberNames[sel], style = MaterialTheme.typography.titleLarge)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) { Text(Content.enNumberNames[sel], style = MaterialTheme.typography.titleLarge, color = C.Sky) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                BigButton("🔊 عربي", color = C.Coral, tag = "num_ar") { vm.speaker.say(Content.arNumberNames[sel], "ar", key = "num_$sel") }
                BigButton("🔊 English", color = C.Sky, tag = "num_en") { vm.speaker.say(Content.enNumberNames[sel], "en", key = "num_$sel") }
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            (1..max).forEach { n ->
                Column(
                    Modifier.size(72.dp).shadow(3.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                        .background(if (n == sel) C.Sun else C.White).clickable { sel = n }.testTag("num_$n"),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                ) {
                    Text(arDigits("$n"), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text("$n", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
