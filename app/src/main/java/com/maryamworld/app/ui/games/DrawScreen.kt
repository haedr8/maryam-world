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
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.draw.shadow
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
import kotlinx.coroutines.delay

/** One line drawn with the finger. */
private class Stroke2(val points: List<Offset>, val color: Color, val width: Float)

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
)

private val sizes = listOf(8f, 18f, 34f)

/** Free drawing and colouring pictures by tapping their parts. */
@Composable
fun DrawScreen(vm: AppViewModel, child: Child) {
    val colors = remember { Content.plants.categories.first { it.id == "colors" }.items }
    var color by remember { mutableStateOf(Color(colors.first().color!!)) }
    var pen by remember { mutableIntStateOf(1) }
    var eraser by remember { mutableStateOf(false) }
    var mode by remember { mutableIntStateOf(0) } // 0 = free, 1 = colouring
    var pageIdx by remember { mutableIntStateOf(0) }
    val strokes = remember { mutableStateListOf<Stroke2>() }
    var current by remember { mutableStateOf<List<Offset>>(emptyList()) }
    val fills = remember { mutableStateMapOf<String, Color>() } // "page/region" -> colour
    val maryam = rememberMaryam(MaryamEvent.Explaining)
    var praised by remember { mutableStateOf(setOf<String>()) }

    LaunchedEffect(mode) { delay(300); vm.speaker.say(if (mode == 0) "هيا نرسم!" else "اختر لوناً واضغط على الصورة لتلوّنها") }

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

        BoxWithConstraints(Modifier.fillMaxWidth().widthIn(max = 620.dp)) {
            Box(
                Modifier.fillMaxWidth().aspectRatio(1f).shadow(4.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                    .background(Color.White).testTag("canvas").semantics { contentDescription = "لوحة الرسم" },
            ) {
                if (mode == 0) {
                    Canvas(
                        Modifier.fillMaxSize().pointerInput(color, pen, eraser) {
                            detectDragGestures(
                                onDragStart = { current = listOf(it) },
                                onDrag = { ch, _ -> current = current + ch.position },
                                onDragEnd = {
                                    if (current.isNotEmpty()) strokes.add(Stroke2(current, if (eraser) Color.White else color, sizes[pen] * (if (eraser) 2f else 1f)))
                                    current = emptyList()
                                    if (strokes.size == 6 && "free" !in praised) { praised = praised + "free"; vm.lessonDone("lesson:DRAW"); maryam.react(MaryamEvent.Correct); vm.speaker.say("رسمة جميلة!") }
                                },
                            )
                        }.pointerInput(color, pen, eraser) {
                            detectTapGestures { strokes.add(Stroke2(listOf(it, it + Offset(.5f, .5f)), if (eraser) Color.White else color, sizes[pen] * (if (eraser) 2f else 1f))) }
                        },
                    ) {
                        fun draw(pts: List<Offset>, c: Color, w: Float) {
                            if (pts.isEmpty()) return
                            val path = Path().apply { moveTo(pts[0].x, pts[0].y); pts.drop(1).forEach { lineTo(it.x, it.y) } }
                            drawPath(path, c, style = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        }
                        strokes.forEach { draw(it.points, it.color, it.width) }
                        draw(current, if (eraser) Color.White else color, sizes[pen] * (if (eraser) 2f else 1f))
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
                            drawPath(p, Color(0xFF3A3550), style = Stroke(4f, join = StrokeJoin.Round))
                        }
                    }
                }
            }
        }

        // colours
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            colors.forEach { c ->
                val cc = Color(c.color!!)
                val on = !eraser && cc == color
                Box(
                    Modifier.size(if (on) 54.dp else 48.dp).clip(CircleShape).background(cc)
                        .border(if (on) 4.dp else 2.dp, if (on) C.Blue else Color(0x33000000), CircleShape)
                        .clickable(onClickLabel = c.ar) { color = cc; eraser = false; vm.speaker.say(c.ar) }
                        .testTag("pick_${c.id}").semantics { contentDescription = c.ar },
                )
            }
        }
        if (mode == 0) Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            sizes.forEachIndexed { i, w ->
                Box(
                    Modifier.size(48.dp).clip(CircleShape).background(if (pen == i && !eraser) C.Mint else C.White).border(2.dp, Color(0x22000000), CircleShape)
                        .clickable(onClickLabel = "حجم القلم ${i + 1}") { pen = i; eraser = false }.testTag("size_$i"),
                    contentAlignment = Alignment.Center,
                ) { Box(Modifier.size((6 + i * 8).dp).clip(CircleShape).background(color)) }
            }
            Tab("🧽 ممحاة", eraser, "eraser") { eraser = true }
            Tab("↩️", false, "undo") { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) }
            Tab("🗑️", false, "clear") { strokes.clear() }
        } else Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Tab("🗑️ امسح التلوين", false, "clear_fill") { pages[pageIdx].regions.forEach { fills.remove("${pages[pageIdx].id}/${it.id}") } }
        }
        Text(if (child.isGirl) "أنتِ فنانة صغيرة! 🎨" else "أنتَ فنان صغير! 🎨", style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = C.Soft)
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
        Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp).clip(RoundedCornerShape(16.dp)).background(if (on) C.Blue else C.White).border(2.dp, Color(0x22000000), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 10.dp).testTag(tag),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = if (on) Color.White else Color(0xFF3A3550), fontSize = 18.sp) }
}
