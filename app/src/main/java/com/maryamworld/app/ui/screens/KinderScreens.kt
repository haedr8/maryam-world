package com.maryamworld.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maryamworld.app.AppViewModel
import com.maryamworld.app.Screen
import com.maryamworld.app.content.Content
import com.maryamworld.app.content.Kinder
import com.maryamworld.app.content.VoiceLines.P
import com.maryamworld.app.data.AgeGroup
import com.maryamworld.app.data.Child
import com.maryamworld.app.ui.common.Celebrate
import com.maryamworld.app.ui.common.Pic
import com.maryamworld.app.ui.common.ScenePic
import com.maryamworld.app.ui.components.BigButton
import com.maryamworld.app.ui.components.soft
import com.maryamworld.app.ui.theme.C
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val KgSky = Color(0xFFE6F6FF)
private val KgYard = Color(0xFFE4F7DA)
private val card = RoundedCornerShape(24.dp)

/** One part of «روضة مريم». */
@Composable
fun KinderScreen(vm: AppViewModel, child: Child, part: String) {
    when (part) {
        "bag" -> BagGame(vm)
        "count" -> CountScreen(vm, child)
        "door" -> DoorStory(vm, child)
        "circle" -> CircleTime(vm)
        "corners" -> Corners(vm)
        "self" -> SelfCare(vm)
        "slide" -> SlideGame(vm)
        "bubbles" -> BubblesGame(vm, child)
        "freeze" -> FreezeDance(vm)
        "home" -> HomeTime(vm, child)
        else -> SequenceGame(vm, child, Kinder.sequences.first { it.id == part })
    }
}

// ------------------------------------------------------------------ shared pieces

@Composable
private fun Page(bg: Color, tag: String, content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.fillMaxSize().background(bg).verticalScroll(rememberScrollState()).padding(14.dp).testTag(tag),
    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp), content = content,
)

/** The teacher, Sitt Nour, and her speech bubble. Tapping it says the sentence again. */
@Composable
fun NourSays(vm: AppViewModel, line: P) {
    Row(Modifier.widthIn(max = 640.dp).fillMaxWidth().clickable(onClickLabel = "اسمع مرة ثانية") { vm.say(line) }.testTag("nour_says"), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(96.dp).soft(CircleShape).clip(CircleShape).background(Color(0xFFEDE3FF)).border(4.dp, C.White, CircleShape), contentAlignment = Alignment.Center) {
            Pic(Kinder.NOUR, 92.dp, description = "ست نور")
        }
        Spacer(Modifier.width(8.dp))
        Text("🔊 " + line.text, style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.weight(1f).soft(card).background(C.White, card).padding(horizontal = 16.dp, vertical = 12.dp))
    }
}

/** A big picture answer: the picture tells the child what it is, the words are for the parent. */
@Composable
private fun PicCard(text: String, tag: String, w: Dp, mark: Color? = null, faded: Boolean = false, enabled: Boolean = true, onClick: () -> Unit, pic: @Composable (Dp) -> Unit) {
    Column(
        Modifier.width(w).soft(card).clip(card).background(C.White).border(4.dp, mark ?: Color.Transparent, card)
            .clickable(enabled = enabled, onClick = onClick).testTag(tag).alpha(if (faded) .4f else 1f).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        pic(w * .66f)
        Text(text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}

/** Cards two (phones) or three to a row, always inside the screen. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Cards(maxCols: Int = 3, content: @Composable (Dp) -> Unit) = BoxWithConstraints(Modifier.widthIn(max = 720.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
    val cols = if (maxWidth < 480.dp) 2 else maxCols
    val w = ((maxWidth - 12.dp * (cols - 1)) / cols).coerceAtMost(210.dp) - 1.dp
    FlowRow(Modifier.fillMaxWidth(), maxItemsInEachRow = cols, horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(12.dp)) { content(w) }
}

/** The end of a part: stars, and one big button to the next part of the kindergarten day. */
@Composable
private fun Finished(vm: AppViewModel, part: String, line: P, bg: Color, again: (() -> Unit)? = null) {
    LaunchedEffect(Unit) { Celebrate.fire(); vm.lessonDone("lesson:kg_$part"); vm.say(line) }
    val next = Kinder.dayOrder.getOrNull(Kinder.dayOrder.indexOf(part) + 1)
    Page(bg, "kg_done") {
        MaryamFacePic("clap", 190.dp)
        Text(line.text, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center, color = C.Head)
        Text("★ ★ ★", fontSize = 38.sp, color = C.Sun, fontWeight = FontWeight.Bold)
        if (next != null) BigButton("${Kinder.titles[next]}  ←", Modifier.widthIn(min = 260.dp), color = C.Mint, tag = "kg_next_part") { vm.continueTo(Screen.Kinder(next)) }
        if (again != null) BigButton("🔄 مرة ثانية", Modifier.widthIn(min = 260.dp), color = C.Plum, tag = "kg_again", onClick = again)
        BigButton("🏠 روضة مريم", Modifier.widthIn(min = 260.dp), color = C.White, textColor = C.Ink, tag = "kg_exit") { vm.back() }
    }
}

// ------------------------------------------------------------------ باب الروضة

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DoorStory(vm: AppViewModel, child: Child) {
    val who = remember { Kinder.escort(vm.settings.kinderEscort(child.id)) }
    val both = who.id == "both"
    var step by remember { mutableIntStateOf(0) }
    val byes = remember { mutableStateListOf<Int>() }
    var way by remember { mutableStateOf<Kinder.Way?>(null) }
    if (step == 7) { Finished(vm, "door", Kinder.doorEnd, KgSky) { step = 0; byes.clear(); way = null }; return }
    val line = when (step) {
        0 -> Kinder.doorStart; 1 -> Kinder.doorGate; 2 -> Kinder.doorRitual; 3 -> who.leave
        4 -> Kinder.missAsk; 5 -> Kinder.doorPlay; else -> who.came
    }
    LaunchedEffect(step) { delay(300); vm.say(line) }
    Page(KgSky, "kg_door") {
        ScenePic(when (step) {
            0 -> "kg_home"; 1 -> "kg_gate"; 2 -> if (both) "kg_hug" else "kg_wave"; 3 -> "kg_wave"
            4 -> "kg_class"; 5 -> "kg_yard"; else -> if (both) "kg_return" else "kg_run"
        })
        NourSays(vm, line)
        when (step) {
            2 -> {
                // the same three steps every time: that is what makes a goodbye easy
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Kinder.ritual.forEachIndexed { i, b ->
                        val done = i in byes
                        Column(Modifier.width(100.dp).soft(card).clip(card).background(if (done) C.Mint.copy(alpha = .3f) else C.White)
                            .clickable(enabled = !done) {
                                byes.add(i)
                                vm.say(b.label) { if (byes.size == 3) vm.say(who.bye) }
                                if (byes.size == 3) Celebrate.fire()
                            }.testTag("kg_bye_$i").padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (done) "✅" else b.emoji, fontSize = 44.sp)
                            Text(b.label.text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                        }
                    }
                }
                if (byes.size == 3) {
                    Text("👋 " + who.bye.text, style = MaterialTheme.typography.titleLarge, color = C.Head, textAlign = TextAlign.Center)
                    BigButton("ندخل للروضة ←", Modifier.widthIn(min = 240.dp), color = C.Coral, tag = "kg_go") { step = 3 }
                }
            }
            4 -> {
                Cards { w ->
                    Kinder.missWays.forEach { m ->
                        PicCard(m.label.text, if (m.ok) "kg_ok" else "kg_no", w, mark = if (way == m) (if (m.ok) C.Mint else C.Peach) else null, onClick = { way = m; vm.say(m.say) }) { Pic(m.pic, it) }
                    }
                }
                way?.let { m ->
                    Text(m.say.text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().clip(card).background((if (m.ok) C.Mint else C.Peach).copy(alpha = .3f)).padding(14.dp))
                    if (m.ok) BigButton("التالي ←", Modifier.widthIn(min = 240.dp), color = C.Coral, tag = "kg_go") { step = 5 }
                }
            }
            else -> BigButton("التالي ←", Modifier.widthIn(min = 240.dp), color = C.Coral, tag = "kg_go") { step++ }
        }
    }
}

// ------------------------------------------------------------------ وقت الرجعة

@Composable
private fun HomeTime(vm: AppViewModel, child: Child) {
    val who = remember { Kinder.escort(vm.settings.kinderEscort(child.id)) }
    val picked = remember { mutableStateListOf<Int>() }
    var end by remember { mutableStateOf(false) }
    if (end) { Finished(vm, "home", Kinder.homeEnd, KgSky); return }
    LaunchedEffect(Unit) { delay(300); vm.sayAll(listOf(who.came, Kinder.homeAsk)) }
    Page(KgSky, "kg_home") {
        ScenePic(if (who.id == "both") "kg_return" else "kg_run")
        Text(who.came.text, style = MaterialTheme.typography.titleLarge, color = C.Head, textAlign = TextAlign.Center)
        NourSays(vm, Kinder.homeAsk)
        if (picked.isNotEmpty()) BigButton("خلص ✅", Modifier.widthIn(min = 240.dp), color = C.Coral, tag = "kg_go") { end = true }
        Cards { w ->
            Kinder.did.forEachIndexed { i, d ->
                PicCard(d.label.text, "kg_did_$i", w, mark = if (i in picked) C.Mint else null, onClick = { if (i !in picked) picked.add(i); vm.say(d.label) }) { Pic(d.pic, it) }
            }
        }
    }
}

// ------------------------------------------------------------------ نرتّب الخطوات (الصباح، الأكل)

@Composable
private fun SequenceGame(vm: AppViewModel, child: Child, s: Kinder.Sequence) {
    val shuffled = remember { s.steps.indices.shuffled() }
    var done by remember { mutableIntStateOf(0) }
    var misses by remember { mutableIntStateOf(0) }
    var end by remember { mutableStateOf(false) }
    if (end) { Finished(vm, s.id, s.end, KgSky); return }
    LaunchedEffect(Unit) { delay(300); vm.say(s.intro) }
    LaunchedEffect(done) { if (done == s.steps.size) { delay(1800); end = true } }
    // the smallest children, and anyone who missed twice, see the next step light up
    val hint = misses >= 2 || child.age == AgeGroup.A2_3
    Page(KgSky, "kg_sequence") {
        NourSays(vm, s.intro)
        Row(Modifier.widthIn(max = 520.dp).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            s.steps.forEachIndexed { i, st ->
                Box(Modifier.weight(1f).height(70.dp).clip(RoundedCornerShape(18.dp)).background(if (i < done) C.Mint.copy(alpha = .3f) else C.White.copy(alpha = .7f)), contentAlignment = Alignment.Center) {
                    if (i < done) Pic(st.pic, 48.dp) else Text("${i + 1}", fontSize = 24.sp, color = C.Soft, fontWeight = FontWeight.Bold)
                }
            }
        }
        Cards { w ->
            shuffled.forEach { i ->
                val st = s.steps[i]
                PicCard(st.line.text, if (i == done) "kg_ok" else "kg_no", w, mark = if (hint && i == done) C.Sun else null, faded = i < done, enabled = i >= done, onClick = {
                    if (i == done) { vm.answer("kg:${s.id}:$i", true, misses == 0); done++; misses = 0; vm.say(st.line) }
                    else { misses++; vm.say(Kinder.stepRetry) }
                }) { Pic(st.pic, it) }
            }
        }
    }
}

// ------------------------------------------------------------------ جنطة الروضة

@Composable
private fun BagGame(vm: AppViewModel) {
    val things = remember { (Kinder.bagYes.map { it.pic } + Kinder.bagStay.shuffled().take(3)).shuffled() }
    val inBag = remember { mutableStateListOf<String>() }
    var no by remember { mutableStateOf<String?>(null) }
    var end by remember { mutableStateOf(false) }
    if (end) { Finished(vm, "bag", Kinder.bagEnd, KgSky); return }
    LaunchedEffect(Unit) { delay(300); vm.say(Kinder.bagIntro) }
    LaunchedEffect(inBag.size) { if (inBag.size == Kinder.bagYes.size) { delay(1600); end = true } }
    Page(KgSky, "kg_bag") {
        NourSays(vm, Kinder.bagIntro)
        Row(Modifier.widthIn(max = 520.dp).fillMaxWidth().soft(card).clip(card).background(Color(0xFFFFE3EE)).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Pic("kg_bag", 92.dp)
            Kinder.bagYes.forEach { y ->
                Box(Modifier.weight(1f).height(56.dp), contentAlignment = Alignment.Center) { if (y.pic in inBag) Pic(y.pic, 48.dp) else Text("•", fontSize = 30.sp, color = C.Soft) }
            }
        }
        Cards(4) { w ->
            things.forEach { t ->
                val y = Kinder.bagYes.firstOrNull { it.pic == t }
                val name = y?.line?.text ?: Content.home.all.first { it.id == t }.ar
                PicCard(name, if (y == null) "kg_no" else if (t in inBag) "kg_in" else "kg_ok", w, mark = if (no == t) C.Peach else null, faded = t in inBag, enabled = t !in inBag, onClick = {
                    if (y != null) { no = null; inBag.add(t); vm.say(y.line) } else { no = t; vm.say(Kinder.bagNo) }
                }) { Pic(t, it) }
            }
        }
    }
}

// ------------------------------------------------------------------ الحلقة الصباحية

@Composable
private fun CircleTime(vm: AppViewModel) {
    val today = remember { Kinder.days[Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1] }
    var step by remember { mutableIntStateOf(0) }
    var pick by remember(step) { mutableStateOf<P?>(null) }
    if (step == 3) { Finished(vm, "circle", Kinder.circleEnd, KgSky); return }
    val line = when (step) { 0 -> Kinder.circleHello; 1 -> Kinder.weatherAsk; else -> Kinder.moodAsk }
    LaunchedEffect(step) { delay(300); if (step == 0) vm.sayAll(listOf(line, today)) else vm.say(line) }
    Page(KgSky, "kg_circle") {
        if (step == 0) ScenePic("kg_class")
        NourSays(vm, line)
        if (step == 0) {
            Row(Modifier.soft(card).clip(card).background(C.White).clickable { vm.say(today) }.testTag("kg_today").padding(horizontal = 20.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Pic("kg_calendar", 72.dp); Spacer(Modifier.width(12.dp)); Text(today.text, style = MaterialTheme.typography.headlineMedium, color = C.Head)
            }
            BigButton("التالي ←", Modifier.widthIn(min = 240.dp), color = C.Coral, tag = "kg_go") { step = 1 }
            return@Page
        }
        val opts = if (step == 1) Kinder.weather else Kinder.moods
        Cards { w ->
            opts.forEach { o ->
                // every answer is right: the child says how it is
                PicCard(if (step == 1) o.label.text else moodName(o.pic), "kg_ok", w, mark = if (pick == o.label) C.Mint else null, onClick = { pick = o.label; vm.say(o.label) }) {
                    if (step == 1) Pic(o.pic, it) else MaryamFacePic(o.pic, it)
                }
            }
        }
        pick?.let {
            if (step == 2) Text(it.text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, modifier = Modifier.clip(card).background(C.White).padding(14.dp))
            BigButton("التالي ←", Modifier.widthIn(min = 240.dp), color = C.Coral, tag = "kg_go") { step++ }
        }
    }
}

private fun moodName(pic: String) = when (pic) { "happy" -> "فرح"; "sad" -> "زعل"; else -> "نعاس" }

// ------------------------------------------------------------------ أركان الصف

@Composable
private fun Corners(vm: AppViewModel) {
    LaunchedEffect(Unit) { delay(300); vm.say(Kinder.cornersIntro) }
    val corners = remember {
        listOf(
            Triple("ارسم ولوّن", "crayon", Screen.Draw), Triple("مكتبة الحكايات", "books", Screen.Stories),
            Triple("الحروف العربية", "pencil", Screen.Letters("ar")), Triple("الأرقام", "star", Screen.Numbers),
            Triple("لعبة الذاكرة", "puzzle", Screen.Memory), Triple("رتّب غرفتك", "blocks", Screen.Drag("toys")),
        )
    }
    Page(KgSky, "kg_corners") {
        NourSays(vm, Kinder.cornersIntro)
        Cards { w ->
            corners.forEachIndexed { i, (t, pic, screen) ->
                PicCard(t, "kg_corner_$i", w, onClick = { vm.lessonDone("lesson:kg_corners"); vm.go(screen) }) { Pic(pic, it) }
            }
        }
        BigButton("${Kinder.titles["meal"]}  ←", Modifier.widthIn(min = 240.dp), color = C.Mint, tag = "kg_next_part") { vm.continueTo(Screen.Kinder("meal")) }
    }
}

// ------------------------------------------------------------------ أدبّر نفسي

@Composable
private fun SelfCare(vm: AppViewModel) {
    var i by remember { mutableIntStateOf(0) }
    var right by remember(i) { mutableStateOf(false) }
    var missed by remember(i) { mutableStateOf(false) }
    val q = Kinder.situations.getOrNull(i)
    if (q == null) { Finished(vm, "self", Kinder.selfEnd, KgSky); return }
    val goodFirst = remember(i) { kotlin.random.Random.nextBoolean() }
    LaunchedEffect(i) { delay(300); vm.say(q.line) }
    Page(KgSky, "kg_self") {
        NourSays(vm, q.line)
        Text("${i + 1} / ${Kinder.situations.size}", style = MaterialTheme.typography.bodySmall, color = C.Ink)
        Cards(2) { w ->
            listOf(goodFirst, !goodFirst).forEach { good ->
                PicCard((if (good) q.good else q.bad).text, if (good) "kg_ok" else "kg_no", w,
                    mark = if (good && right) C.Mint else if (!good && missed) C.Peach else null, faded = !good && right, enabled = !right, onClick = {
                        vm.answer("kg:self:$i", good, !missed)
                        if (good) { right = true; vm.sayAll(listOf(q.good, q.say)) } else { missed = true; vm.sayAll(listOf(q.bad, Kinder.selfRetry)) }
                    }) { Pic(if (good) q.goodPic else q.badPic, it) }
            }
        }
        if (right) {
            Text("💡 " + q.say.text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().clip(card).background(C.Mint.copy(alpha = .3f)).padding(14.dp))
            BigButton("التالي ←", Modifier.widthIn(min = 240.dp), color = C.Coral, tag = "kg_go") { i++ }
        }
    }
}

// ------------------------------------------------------------------ الساحة: الزحليقة

private const val STEPS = 5

@Composable
private fun SlideGame(vm: AppViewModel) {
    var step by remember { mutableIntStateOf(0) }
    var round by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    val climb = remember { Animatable(0f) }
    val slide = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    if (round == 3) { Finished(vm, "slide", Kinder.yardEnd, KgYard) { round = 0 }; return }
    LaunchedEffect(Unit) { delay(300); vm.say(Kinder.slideIntro) }
    fun up() {
        if (busy) return
        busy = true; step++
        vm.speaker.say(Content.arNumberNames[step])
        scope.launch {
            climb.animateTo(step / STEPS.toFloat(), tween(350))
            if (step == STEPS) {
                delay(600); vm.say(Kinder.slideDown)
                slide.animateTo(1f, tween(1300, easing = FastOutSlowInEasing))
                delay(700); round++; step = 0; climb.snapTo(0f); slide.snapTo(0f)
            }
            busy = false
        }
    }
    Page(KgYard, "kg_slide") {
        NourSays(vm, Kinder.slideIntro)
        // drawn left to right whatever the language: the slide goes down to the left
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            BoxWithConstraints(Modifier.widthIn(max = 560.dp).fillMaxWidth().height(330.dp).clip(RoundedCornerShape(28.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFFBFE6FF), Color(0xFFEAF8FF))))
                .clickable(onClickLabel = "اصعد") { up() }.testTag("kg_climb")) {
                val w = maxWidth; val h = maxHeight
                Canvas(Modifier.fillMaxSize()) {
                    val W = size.width; val H = size.height
                    drawCircle(Color(0xFFFFD45C), H * .09f, Offset(W * .12f, H * .14f))
                    drawRect(Color(0xFF9EDB7C), Offset(0f, H * .86f), Size(W, H * .14f))
                    val th = H * .045f
                    // the legs and the platform
                    drawLine(Color(0xFF6FA8E8), Offset(W * .62f, H * .36f), Offset(W * .62f, H * .88f), th, StrokeCap.Round)
                    // the chute
                    val p = Path().apply { moveTo(W * .64f, H * .36f); cubicTo(W * .46f, H * .4f, W * .42f, H * .84f, W * .14f, H * .84f) }
                    drawPath(p, Color(0xFFE8554B), style = Stroke(th * 2.4f, cap = StrokeCap.Round))
                    drawPath(p, Color(0xFFFFC94A), style = Stroke(th * 1.3f, cap = StrokeCap.Round))
                    // the ladder: two rails and the steps to count
                    drawLine(Color(0xFF49B98C), Offset(W * .66f, H * .34f), Offset(W * .8f, H * .88f), th * .8f, StrokeCap.Round)
                    drawLine(Color(0xFF49B98C), Offset(W * .78f, H * .34f), Offset(W * .92f, H * .88f), th * .8f, StrokeCap.Round)
                    for (i in 1..STEPS) {
                        val t = 1f - i / STEPS.toFloat(); val x = W * (.66f + .14f * t); val y = H * (.36f + .46f * t)
                        drawLine(if (i <= step) Color(0xFFFFC94A) else C.White, Offset(x + W * .015f, y), Offset(x + W * .105f, y), th, StrokeCap.Round)
                    }
                }
                val s = h * .34f
                val c = climb.value; val d = slide.value
                val (fx, fy) = if (d > 0f) {
                    val u = 1 - d
                    Pair(u * u * u * .64f + 3 * u * u * d * .46f + 3 * u * d * d * .42f + d * d * d * .14f,
                        u * u * u * .36f + 3 * u * u * d * .4f + 3 * u * d * d * .84f + d * d * d * .84f)
                } else Pair(.86f - .15f * c, .88f - .5f * c)
                MaryamFacePic(if (d > 0f) "excited" else if (step == 0) "wave" else "happy", s, Modifier.offset(x = w * fx - s / 2, y = h * fy - s * .92f))
            }
        }
        Text("⭐".repeat(round) + "☆".repeat(3 - round), fontSize = 30.sp, color = C.Sun)
        BigButton("⬆️ اصعد", Modifier.widthIn(min = 240.dp), color = C.Mint, tag = "kg_up") { up() }
    }
}

// ------------------------------------------------------------------ الساحة: الفقاعات

private const val BUBBLES = 10

@Composable
private fun BubblesGame(vm: AppViewModel, child: Child) {
    var popped by remember { mutableIntStateOf(0) }
    val slots = if (child.age == AgeGroup.A2_3) 4 else 6
    // each slot holds the number of its bubble: a popped bubble gets a new number, so a new place and colour
    val ids = remember { mutableStateListOf<Int>().apply { addAll(0 until slots) } }
    if (popped >= BUBBLES) { Finished(vm, "bubbles", Kinder.yardEnd, KgYard) { popped = 0 }; return }
    LaunchedEffect(Unit) { delay(300); vm.say(Kinder.bubblesIntro) }
    val t = rememberInfiniteTransition(label = "bubbles")
    val phase by t.animateFloat(0f, 1f, infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart), label = "up")
    val colors = listOf(C.Sky, C.Coral, C.Sun, C.Mint, C.Plum, Color(0xFFFF8FC0))
    Column(Modifier.fillMaxSize().background(KgYard).padding(14.dp).testTag("kg_bubbles"), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        NourSays(vm, Kinder.bubblesIntro)
        Text("$popped / $BUBBLES", style = MaterialTheme.typography.titleLarge, color = C.Head, modifier = Modifier.testTag("kg_popped"))
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Brush.verticalGradient(listOf(Color(0xFFBFE6FF), Color(0xFFEAF8FF))))) {
            val w = maxWidth; val h = maxHeight; val s = minOf(w / 4.2f, h / 3.2f, 110.dp).coerceAtLeast(56.dp)
            ids.forEachIndexed { slot, id ->
                val col = (slot + .5f) / slots
                val y = 1f - (phase + ((id * 37) % 100) / 100f) % 1f
                val c = colors[id % colors.size]
                Box(Modifier.offset(x = (w * col - s / 2).coerceIn(0.dp, w - s), y = (h - s) * y).size(s).clip(CircleShape)
                    .background(Brush.radialGradient(listOf(C.White.copy(alpha = .75f), c.copy(alpha = .55f))))
                    .border(3.dp, C.White, CircleShape)
                    .clickable {
                        popped++; ids[slot] = id + slots + 1
                        com.maryamworld.app.Sfx.play(com.maryamworld.app.Sfx.S.TAP)
                        vm.speaker.say(Content.arNumberNames[popped.coerceAtMost(BUBBLES)])
                    }.testTag("kg_bubble_$slot").semantics { contentDescription = "فقاعة" })
            }
        }
    }
}

// ------------------------------------------------------------------ الساحة: ارگص وأوگف

@Composable
private fun FreezeDance(vm: AppViewModel) {
    var state by remember { mutableIntStateOf(0) } // 0 ready, 1 dancing, 2 frozen, 3 done
    var round by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { delay(300); vm.say(Kinder.freezeIntro) }
    LaunchedEffect(state) {
        when (state) {
            1 -> { vm.speaker.playSong("kinder", fromMs = round * 9000); delay(5000L + (0..3).random() * 1000L); state = 2 }
            2 -> { vm.say(Kinder.freezeStop); delay(4500); round++; state = if (round >= 4) 3 else 1 }
        }
    }
    DisposableEffect(Unit) { onDispose { vm.speaker.stop() } }
    if (state == 3) { Finished(vm, "freeze", Kinder.yardEnd, KgYard) { round = 0; state = 1 }; return }
    val t = rememberInfiniteTransition(label = "dance")
    val sway by t.animateFloat(-9f, 9f, infiniteRepeatable(tween(420), RepeatMode.Reverse), label = "sway")
    Page(when (state) { 1 -> Color(0xFFFFF3C9); 2 -> Color(0xFFCFE8FF); else -> KgYard }, "kg_freeze") {
        NourSays(vm, if (state == 2) Kinder.freezeStop else Kinder.freezeIntro)
        Box(Modifier.size(280.dp), contentAlignment = Alignment.Center) {
            MaryamFacePic(if (state == 2) "surprised" else "excited", 260.dp, if (state == 1) Modifier.rotate(sway) else Modifier)
        }
        Text(when (state) { 1 -> "🎵 💃 🎵"; 2 -> "🧊 ✋ 🧊"; else -> "🎵" }, fontSize = 44.sp)
        if (state == 0) BigButton("▶ يلا نرگص", Modifier.widthIn(min = 240.dp), color = C.Coral, tag = "kg_dance") { state = 1 }
        else Text("⭐".repeat(round) + "☆".repeat(4 - round), fontSize = 30.sp, color = C.Sun)
    }
}

// ------------------------------------------------------------------ كم يوم باقي؟

private val dayFormat get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

/** Whole days from today to [day] ("yyyy-MM-dd"); negative when it has passed, null when it is not a date. */
fun daysUntil(day: String?, now: Calendar = Calendar.getInstance()): Int? {
    val d = day?.let { runCatching { dayFormat.parse(it) }.getOrNull() } ?: return null
    val a = dayFormat.parse(dayFormat.format(now.time))!!
    return Math.round((d.time - a.time) / 86_400_000.0).toInt() // rounding: a summer-time day has 23 or 25 hours
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CountScreen(vm: AppViewModel, child: Child) {
    val n = remember { daysUntil(vm.settings.kinderStart(child.id)) }
    val line = when { n == null -> Kinder.countAsk; n > 0 -> Kinder.countSoon; n == 0 -> Kinder.countToday; else -> Kinder.countStarted }
    LaunchedEffect(Unit) {
        delay(300); vm.lessonDone("lesson:kg_count")
        vm.say(line) { if (n != null && n in 1..20) vm.speaker.say(Content.arNumberNames[n]) }
    }
    Page(KgSky, "kg_count") {
        NourSays(vm, line)
        Pic("kg_calendar", 150.dp)
        if (n != null && n > 0) {
            Text("$n", fontSize = 84.sp, color = C.Coral, fontWeight = FontWeight.Bold, modifier = Modifier.testTag("kg_days"))
            Text(if (n == 1) "باچر الروضة! 🎒" else "يوم باقي على الروضة 🎒", style = MaterialTheme.typography.titleLarge, color = C.Head)
            // one night, one moon: small children count better with things than with numbers
            if (n <= 14) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(6.dp)) { repeat(n) { Pic("crescent", 44.dp) } }
        }
        if (n == null) Text("👪 للأهل: افتحوا القفل 🔒، واختاروا أول يوم من «الاستعداد للروضة».", style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        BigButton("${Kinder.titles["bag"]}  ←", Modifier.widthIn(min = 240.dp), color = C.Mint, tag = "kg_next_part") { vm.continueTo(Screen.Kinder("bag")) }
    }
}
