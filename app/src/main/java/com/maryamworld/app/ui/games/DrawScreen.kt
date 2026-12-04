package com.maryamworld.app.ui.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maryamworld.app.AppViewModel
import com.maryamworld.app.content.Content
import com.maryamworld.app.data.Child
import com.maryamworld.app.ui.components.MaryamSays
import com.maryamworld.app.ui.maryam.MaryamEvent
import com.maryamworld.app.ui.maryam.rememberMaryam
import com.maryamworld.app.ui.theme.C
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import kotlinx.coroutines.delay

/** One line drawn with the finger. */
private class Stroke2(val points: List<Offset>, val color: Color, val width: Float, val brush: Brush = Brush.PENCIL) {
    /** Spray dots are worked out once, so the drawing does not flicker. */
    val dots: List<Offset> by lazy {
        val r = kotlin.random.Random(points.size * 31 + width.toInt())
        points.flatMap { p ->
            List(6) { val a = r.nextFloat() * 6.283f; val d = r.nextFloat() * width; Offset(p.x + kotlin.math.cos(a) * d, p.y + kotlin.math.sin(a) * d) }
        }
    }
}

/** A part of a colouring picture: its outline, in a 0..1 square. */
private class Region(val id: String, val build: (Path, Size) -> Unit)

private class Page(val id: String, val title: String, val regions: List<Region>)

private fun rect(l: Float, t: Float, r: Float, b: Float) = { p: Path, s: Size -> p.addRect(androidx.compose.ui.geometry.Rect(l * s.width, t * s.height, r * s.width, b * s.height)) }
private fun oval(l: Float, t: Float, r: Float, b: Float) = { p: Path, s: Size -> p.addOval(androidx.compose.ui.geometry.Rect(l * s.width, t * s.height, r * s.width, b * s.height)) }
private fun poly(vararg xy: Float) = { p: Path, s: Size ->
    p.moveTo(xy[0] * s.width, xy[1] * s.height)
    var i = 2
    while (i < xy.size) { p.lineTo(xy[i] * s.width, xy[i + 1] * s.height); i += 2 }
    p.close()
}

/** Colouring pictures made of simple parts; regions later in the list sit on top. */
private val pages = listOf(
    Page("house", "🏠 البيت", listOf(
        Region("sky", rect(0f, 0f, 1f, .72f)), Region("ground", rect(0f, .72f, 1f, 1f)),
        Region("sun", oval(.72f, .06f, .94f, .28f)),
        Region("wall", rect(.22f, .42f, .7f, .8f)), Region("roof", poly(.16f, .44f, .46f, .16f, .76f, .44f)),
        Region("door", rect(.4f, .58f, .52f, .8f)), Region("window", rect(.27f, .5f, .36f, .6f)), Region("window2", rect(.57f, .5f, .66f, .6f)),
    )),
    Page("fish", "🐟 السمكة", listOf(
        Region("water", rect(0f, 0f, 1f, 1f)),
        Region("tail", poly(.18f, .5f, .04f, .3f, .04f, .7f)),
        Region("body", oval(.16f, .3f, .78f, .7f)),
        Region("fin", poly(.4f, .32f, .5f, .16f, .58f, .33f)),
        Region("eye", oval(.62f, .4f, .7f, .48f)),
        Region("bubble1", oval(.82f, .2f, .9f, .28f)), Region("bubble2", oval(.86f, .06f, .92f, .12f)),
    )),
    Page("flower", "🌼 الوردة", listOf(
        Region("bg", rect(0f, 0f, 1f, 1f)),
        Region("stem", rect(.47f, .48f, .53f, .95f)), Region("leaf", oval(.53f, .66f, .75f, .76f)),
        Region("p1", oval(.38f, .08f, .62f, .32f)), Region("p2", oval(.58f, .2f, .82f, .44f)), Region("p3", oval(.5f, .38f, .74f, .62f)),
        Region("p4", oval(.26f, .38f, .5f, .62f)), Region("p5", oval(.18f, .2f, .42f, .44f)),
        Region("middle", oval(.4f, .24f, .6f, .44f)),
    )),
    Page("balloons", "🎈 البالونات", listOf(
        Region("bg", rect(0f, 0f, 1f, 1f)),
        Region("b1", oval(.12f, .12f, .38f, .46f)), Region("b2", oval(.38f, .04f, .64f, .38f)), Region("b3", oval(.62f, .14f, .88f, .48f)),
        Region("string1", poly(.25f, .46f, .27f, .46f, .5f, .9f, .48f, .9f)), Region("string2", poly(.5f, .38f, .52f, .38f, .51f, .9f, .49f, .9f)),
        Region("string3", poly(.73f, .48f, .75f, .48f, .52f, .9f, .5f, .9f)),
        Region("hand", oval(.42f, .86f, .58f, .98f)),
    )),
    Page("car", "🚗 السيارة", listOf(
        Region("sky", rect(0f, 0f, 1f, .7f)), Region("road", rect(0f, .7f, 1f, 1f)),
        Region("body", rect(.1f, .45f, .9f, .66f)), Region("cabin", poly(.25f, .45f, .33f, .28f, .66f, .28f, .76f, .45f)),
        Region("win1", poly(.3f, .44f, .36f, .32f, .48f, .32f, .48f, .44f)), Region("win2", poly(.52f, .44f, .52f, .32f, .64f, .32f, .71f, .44f)),
        Region("wheel1", oval(.18f, .58f, .36f, .76f)), Region("wheel2", oval(.64f, .58f, .82f, .76f)),
        Region("light", oval(.84f, .5f, .9f, .56f)),
    )),
    Page("butterfly", "🦋 الفراشة", listOf(
        Region("bg", rect(0f, 0f, 1f, 1f)),
        Region("w1", oval(.08f, .14f, .48f, .5f)), Region("w2", oval(.52f, .14f, .92f, .5f)),
        Region("w3", oval(.16f, .48f, .48f, .82f)), Region("w4", oval(.52f, .48f, .84f, .82f)),
        Region("d1", oval(.22f, .26f, .34f, .38f)), Region("d2", oval(.66f, .26f, .78f, .38f)),
        Region("body", oval(.45f, .2f, .55f, .86f)), Region("head", oval(.43f, .1f, .57f, .24f)),
    )),
    Page("rocket", "🚀 الصاروخ", listOf(
        Region("space", rect(0f, 0f, 1f, 1f)),
        Region("star1", oval(.1f, .1f, .16f, .16f)), Region("star2", oval(.82f, .2f, .88f, .26f)), Region("star3", oval(.15f, .7f, .2f, .75f)),
        Region("fire", poly(.42f, .78f, .58f, .78f, .5f, .98f)),
        Region("finL", poly(.38f, .55f, .38f, .8f, .24f, .8f)), Region("finR", poly(.62f, .55f, .62f, .8f, .76f, .8f)),
        Region("body", rect(.38f, .3f, .62f, .8f)), Region("nose", poly(.38f, .3f, .5f, .08f, .62f, .3f)),
        Region("window", oval(.43f, .38f, .57f, .52f)),
    )),
    Page("cat", "🐱 القطة", listOf(
        Region("bg", rect(0f, 0f, 1f, 1f)),
        Region("earL", poly(.2f, .4f, .26f, .1f, .44f, .28f)), Region("earR", poly(.8f, .4f, .74f, .1f, .56f, .28f)),
        Region("face", oval(.16f, .22f, .84f, .86f)),
        Region("eyeL", oval(.3f, .42f, .42f, .56f)), Region("eyeR", oval(.58f, .42f, .7f, .56f)),
        Region("nose", poly(.45f, .6f, .55f, .6f, .5f, .67f)),
        Region("cheekL", oval(.24f, .62f, .36f, .72f)), Region("cheekR", oval(.64f, .62f, .76f, .72f)),
    )),
    Page("tree", "🌳 الشجرة", listOf(
        Region("sky", rect(0f, 0f, 1f, .78f)), Region("grass", rect(0f, .78f, 1f, 1f)),
        Region("sun", oval(.04f, .04f, .22f, .22f)),
        Region("trunk", rect(.44f, .5f, .56f, .86f)),
        Region("c1", oval(.24f, .2f, .56f, .52f)), Region("c2", oval(.44f, .14f, .78f, .48f)), Region("c3", oval(.32f, .06f, .64f, .34f)),
        Region("apple1", oval(.34f, .3f, .4f, .36f)), Region("apple2", oval(.6f, .26f, .66f, .32f)), Region("apple3", oval(.5f, .38f, .56f, .44f)),
    )),
    Page("icecream", "🍦 الآيس كريم", listOf(
        Region("bg", rect(0f, 0f, 1f, 1f)),
        Region("cone", poly(.32f, .5f, .68f, .5f, .5f, .96f)),
        Region("s1", oval(.26f, .32f, .54f, .58f)), Region("s2", oval(.46f, .32f, .74f, .58f)), Region("s3", oval(.34f, .12f, .66f, .42f)),
        Region("cherry", oval(.46f, .04f, .54f, .13f)),
    )),
)

/** The pens a child can draw with. */
private enum class Brush(val label: String) { PENCIL("✏️ قلم"), MARKER("🖍️ ماركر"), CRAYON("🖌️ شمع"), SPRAY("💨 بخاخ"), RAINBOW("🌈 قوس قزح") }

/** Lighter and darker shades of a colour. */
private fun shades(c: Color) = listOf(
    lerp(c, Color.White, .6f), lerp(c, Color.White, .3f), c, lerp(c, Color.Black, .25f), lerp(c, Color.Black, .45f),
)

/** A happy set of colours for "colour it for me". */
private val magic = listOf(0xFFFFC94A, 0xFF8E7CDB, 0xFF3CC6A8, 0xFFFF7A6B, 0xFF5AA9E6, 0xFFFFB074, 0xFFF0648C, 0xFF9BD77E).map { Color(it) }

/** Free drawing with several pens, and colouring pictures by tapping their parts (or letting Maryam colour them). */
@Composable
fun DrawScreen(vm: AppViewModel, child: Child) {
    val colors = remember { Content.plants.categories.first { it.id == "colors" }.items }
    var base by remember { mutableStateOf(Color(colors.first().color!!)) }
    var color by remember { mutableStateOf(base) }
    var widthDp by remember { mutableFloatStateOf(14f) }
    var brush by remember { mutableStateOf(Brush.PENCIL) }
    var eraser by remember { mutableStateOf(false) }
    var mode by remember { mutableIntStateOf(0) } // 0 = free, 1 = colouring
    var pageIdx by remember { mutableIntStateOf(0) }
    val strokes = remember { mutableStateListOf<Stroke2>() }
    var current by remember { mutableStateOf<List<Offset>>(emptyList()) }
    val fills = remember { mutableStateMapOf<String, Color>() } // "page/region" -> colour
    val maryam = rememberMaryam(MaryamEvent.Explaining)
    var praised by remember { mutableStateOf(setOf<String>()) }
    var magicRun by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current

    LaunchedEffect(mode) { delay(300); vm.speaker.say(if (mode == 0) "هيا نرسم!" else "اختر لوناً واضغط على الصورة لتلوّنها") }
    // "colour it for me": the picture fills part by part
    LaunchedEffect(magicRun) {
        if (magicRun == 0) return@LaunchedEffect
        val page = pages[pageIdx]
        page.regions.forEachIndexed { i, r ->
            delay(140)
            fills["${page.id}/${r.id}"] = magic[(i * 3 + magicRun) % magic.size]
        }
        maryam.react(MaryamEvent.Correct)
    }

    fun penNow(pts: List<Offset>) = Stroke2(
        pts, if (eraser) Color.White else color,
        with(density) { widthDp.dp.toPx() } * (if (eraser) 2f else 1f),
        if (eraser) Brush.PENCIL else brush,
    )
    fun finish() {
        if (current.isNotEmpty()) strokes.add(penNow(current))
        current = emptyList()
        if (strokes.size == 6 && "free" !in praised) { praised = praised + "free"; vm.lessonDone("lesson:DRAW"); maryam.react(MaryamEvent.Correct); vm.speaker.say("رسمة جميلة!") }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp).testTag("draw_screen"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        MaryamSays(if (mode == 0) "ارسم ما تحب بإصبعك!" else "اختر لوناً واضغط على أجزاء الصورة", maryam.mood)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Tab("✏️ رسم حر", mode == 0, "draw_free") { mode = 0; eraser = false }
            Tab("🖍️ لوّن الصورة", mode == 1, "draw_color") { mode = 1; eraser = false }
        }
        if (mode == 1) Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pages.forEachIndexed { i, p -> Tab(p.title, pageIdx == i, "page_${p.id}") { pageIdx = i } }
        }

        Box(
            Modifier.fillMaxWidth().widthIn(max = 620.dp).aspectRatio(1f).clip(RoundedCornerShape(20.dp))
                .background(Color.White).border(2.dp, C.Line, RoundedCornerShape(20.dp))
                .testTag("canvas").semantics { contentDescription = "لوحة الرسم" },
        ) {
            if (mode == 0) {
                Canvas(
                    Modifier.fillMaxSize().pointerInput(color, widthDp, eraser, brush) {
                        detectDragGestures(
                            onDragStart = { current = listOf(it) },
                            onDrag = { ch, _ -> current = current + ch.position },
                            onDragEnd = { finish() },
                            onDragCancel = { finish() },
                        )
                    }.pointerInput(color, widthDp, eraser, brush) {
                        detectTapGestures { current = listOf(it, it + Offset(.5f, .5f)); finish() }
                    },
                ) {
                    strokes.forEach { drawStroke(it) }
                    if (current.isNotEmpty()) drawStroke(penNow(current))
                }
            } else {
                val page = pages[pageIdx]
                Canvas(
                    Modifier.fillMaxSize().pointerInput(pageIdx, color) {
                        detectTapGestures { pos ->
                            val s = Size(this.size.width.toFloat(), this.size.height.toFloat())
                            // the part on top wins
                            val hit = page.regions.lastOrNull { r -> contains(Path().also { r.build(it, s) }, pos) }
                            if (hit != null) {
                                fills["${page.id}/${hit.id}"] = color
                                com.maryamworld.app.Sfx.play(com.maryamworld.app.Sfx.S.TAP)
                                if (page.regions.all { "${page.id}/${it.id}" in fills } && page.id !in praised) {
                                    praised = praised + page.id; vm.lessonDone("lesson:DRAW"); maryam.react(MaryamEvent.LessonComplete)
                                    vm.speaker.say(if (child.isGirl) "لوّنتِ الصورة كلها! رائعة" else "لوّنتَ الصورة كلها! رائع")
                                }
                            }
                        }
                    },
                ) {
                    page.regions.forEach { r ->
                        val p = Path().also { r.build(it, this.size) }
                        drawPath(p, fills["${page.id}/${r.id}"] ?: Color.White)
                        drawPath(p, Color(0xFF4A4867), style = Stroke(3.5f, join = StrokeJoin.Round))
                    }
                }
            }
        }

        // colours, then the shades of the chosen colour
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            colors.forEach { c ->
                val cc = Color(c.color!!)
                val on = !eraser && cc == base
                Box(
                    Modifier.size(if (on) 54.dp else 48.dp).clip(CircleShape).background(cc)
                        .border(if (on) 4.dp else 2.dp, if (on) C.Head else Color(0x22000000), CircleShape)
                        .clickable(onClickLabel = c.ar) { base = cc; color = cc; eraser = false; vm.speaker.say(c.ar) }
                        .testTag("pick_${c.id}").semantics { contentDescription = c.ar },
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            shades(base).forEachIndexed { i, c ->
                val on = !eraser && c == color
                Box(
                    Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(c)
                        .border(if (on) 4.dp else 2.dp, if (on) C.Head else Color(0x22000000), RoundedCornerShape(14.dp))
                        .clickable(onClickLabel = "درجة اللون ${i + 1}") { color = c; eraser = false }
                        .testTag("shade_$i").semantics { contentDescription = "درجة اللون ${i + 1}" },
                )
            }
        }
        if (mode == 0) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Brush.entries.forEach { b -> Tab(b.label, !eraser && brush == b, "brush_${b.name.lowercase()}") { brush = b; eraser = false } }
            }
            Row(Modifier.fillMaxWidth().widthIn(max = 620.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("حجم القلم", style = MaterialTheme.typography.bodyMedium, color = C.Ink)
                Slider(
                    value = widthDp, onValueChange = { widthDp = it }, valueRange = 4f..44f,
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("pen_size").semantics { contentDescription = "حجم القلم" },
                    colors = SliderDefaults.colors(thumbColor = C.Head, activeTrackColor = C.Plum, inactiveTrackColor = C.Line),
                )
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(widthDp.coerceIn(4f, 44f).dp).clip(CircleShape).background(if (eraser) Color(0xFFDDDDDD) else color))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Tab("🧽 ممحاة", eraser, "eraser") { eraser = true }
                Tab("↩️", false, "undo") { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) }
                Tab("🗑️", false, "clear") { strokes.clear() }
            }
        } else Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Tab("✨ لوّنها لي", false, "magic_fill") { magicRun++ }
            Tab("🗑️ امسح التلوين", false, "clear_fill") { pages[pageIdx].regions.forEach { fills.remove("${pages[pageIdx].id}/${it.id}") } }
        }
        Text(if (child.isGirl) "أنتِ فنانة صغيرة! 🎨" else "أنتَ فنان صغير! 🎨", style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = C.Soft)
    }
}

/** Draws one line with its pen: pencil, see-through marker, textured crayon, spray dots or rainbow. */
private fun DrawScope.drawStroke(s: Stroke2) {
    val pts = s.points
    if (pts.isEmpty()) return
    fun path(dx: Float = 0f, dy: Float = 0f) = Path().apply { moveTo(pts[0].x + dx, pts[0].y + dy); pts.drop(1).forEach { lineTo(it.x + dx, it.y + dy) } }
    when (s.brush) {
        Brush.PENCIL -> drawPath(path(), s.color, style = Stroke(s.width, cap = StrokeCap.Round, join = StrokeJoin.Round))
        Brush.MARKER -> drawPath(path(), s.color.copy(alpha = .45f), style = Stroke(s.width * 1.6f, cap = StrokeCap.Square, join = StrokeJoin.Round))
        Brush.CRAYON -> {
            drawPath(path(), s.color.copy(alpha = .75f), style = Stroke(s.width, cap = StrokeCap.Round, join = StrokeJoin.Round))
            val d = s.width * .22f
            drawPath(path(d, -d), s.color.copy(alpha = .35f), style = Stroke(s.width * .5f, cap = StrokeCap.Round))
            drawPath(path(-d, d), s.color.copy(alpha = .35f), style = Stroke(s.width * .4f, cap = StrokeCap.Round))
        }
        Brush.SPRAY -> s.dots.forEach { drawCircle(s.color.copy(alpha = .7f), radius = s.width * .07f + 1.2f, center = it) }
        Brush.RAINBOW -> if (pts.size == 1) drawCircle(Color.hsv(0f, .75f, .95f), s.width / 2, pts[0]) else for (i in 1 until pts.size) {
            drawLine(Color.hsv((i * 9f) % 360f, .75f, .95f), pts[i - 1], pts[i], strokeWidth = s.width, cap = StrokeCap.Round)
        }
    }
}
private fun contains(p: Path, o: Offset): Boolean {
    val ap = p.asAndroidPath()
    val b = android.graphics.RectF(); @Suppress("DEPRECATION") ap.computeBounds(b, true)
    val clip = android.graphics.Region(b.left.toInt() - 1, b.top.toInt() - 1, b.right.toInt() + 1, b.bottom.toInt() + 1)
    val reg = android.graphics.Region(); reg.setPath(ap, clip)
    return reg.contains(o.x.toInt(), o.y.toInt())
}

@Composable
private fun Tab(text: String, on: Boolean, tag: String, onClick: () -> Unit) {
    Box(
        Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp).clip(RoundedCornerShape(16.dp)).background(if (on) C.Plum else C.White).border(2.dp, if (on) C.Plum else C.Line, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 10.dp).testTag(tag),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = if (on) Color.White else C.Ink, fontSize = 18.sp) }
}
