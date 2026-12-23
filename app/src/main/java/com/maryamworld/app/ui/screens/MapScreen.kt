package com.maryamworld.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maryamworld.app.AppViewModel
import com.maryamworld.app.ZONES
import com.maryamworld.app.ZONE_GROUPS
import com.maryamworld.app.Zone
import com.maryamworld.app.data.AgeGroup
import com.maryamworld.app.data.Child
import com.maryamworld.app.ui.common.Pic
import com.maryamworld.app.ui.components.squish
import com.maryamworld.app.ui.maryam.MaryamCharacter
import com.maryamworld.app.ui.maryam.MaryamEvent
import com.maryamworld.app.ui.theme.C
import com.maryamworld.app.ui.theme.Display
import kotlinx.coroutines.launch

/** Two colours per area for the bright card gradients of the home screen. */
private val cardColors = mapOf(
    "kinder" to (Color(0xFFBFE6FF) to Color(0xFF7CC4F5)),
    "letters" to (Color(0xFFFFC2E0) to Color(0xFFFF9ACB)),
    "stories" to (Color(0xFFDCCBFF) to Color(0xFFB9A2FF)),
    "numbers" to (Color(0xFFC8F0CD) to Color(0xFF93DDA0)),
    "animals" to (Color(0xFFFFD6AE) to Color(0xFFFFB070)),
    "home" to (Color(0xFFC6E5FF) to Color(0xFF8CC8FF)),
    "plants" to (Color(0xFFE0F4BC) to Color(0xFFBFE58A)),
    "words" to (Color(0xFFE6DAFF) to Color(0xFFC8B2FF)),
    "games" to (Color(0xFFFFEAB0) to Color(0xFFFFD36B)),
    "manners" to (Color(0xFFFFF2C6) to Color(0xFFFFDD80)),
    "helpmama" to (Color(0xFFFFD6E5) to Color(0xFFFFA9C6)),
    "aunt" to (Color(0xFFFFD9EC) to Color(0xFFFFA3CF)),
    "feelings" to (Color(0xFFFFE7C7) to Color(0xFFFFC98A)),
    "ramadan" to (Color(0xFFD9D3FF) to Color(0xFF9F90F0)),
)

/** A child's level, from the stars they collected. */
fun levelName(stars: Int, girl: Boolean): String = when {
    stars < 10 -> if (girl) "مبتدئة" else "مبتدئ"
    stars < 30 -> if (girl) "نجمة صاعدة" else "نجم صاعد"
    stars < 60 -> if (girl) "بطلة" else "بطل"
    stars < 120 -> if (girl) "عبقرية" else "عبقري"
    else -> if (girl) "أسطورة النجوم" else "أسطورة النجوم"
}

/**
 * The home screen: a sunny scene with Maryam and the app's name, the child's stars and level,
 * the big "play with Maryam" button, the areas as bright cards, and a bar of favourite places at the bottom.
 * Everything is sized from the screen width, so small phones, big phones, tablets and folds all fit.
 */
@Composable
fun MapScreen(
    vm: AppViewModel, child: Child, wide: Boolean, welcome: Boolean, onZone: (Zone) -> Unit, onLocked: (Zone) -> Unit,
    onDaily: () -> Unit = {}, onAlbum: () -> Unit = {}, onDraw: () -> Unit = {},
    onReading: () -> Unit = {}, onStories: () -> Unit = {}, onParent: () -> Unit = {},
) {
    val event = if (welcome) MaryamEvent.AppOpened else MaryamEvent.Explaining
    val greet = when {
        welcome && child.isGirl -> "أهلاً ${child.name}، هل أنتِ مستعدة لنتعلم اليوم؟"
        welcome -> "أهلاً ${child.name}، هل أنتَ مستعد لنتعلم اليوم؟"
        child.isGirl -> "اختاري مكاناً لنتعلم يا ${child.name}!"
        else -> "اختر مكاناً لنتعلم يا ${child.name}!"
    }
    fun zone(id: String) = ZONES.first { it.id == id }
    val grid = rememberLazyGridState()
    val scope = rememberCoroutineScope()

    BoxWithConstraints(Modifier.fillMaxSize().background(C.Cream)) {
        val w = maxWidth
        val landscape = maxWidth > maxHeight
        val cols = when {
            w < 340.dp -> 1
            w < 560.dp -> 2
            w < 860.dp -> 3
            else -> 4
        }
        val side = if (w > 700.dp) 28.dp else 14.dp
        val heroH = (if (landscape) maxHeight * .42f else w * .62f).coerceIn(170.dp, 330.dp)
        val barH = 76.dp
        val cardW = (w - side * 2 - 12.dp * (cols - 1)) / cols

        LazyVerticalGrid(
            columns = GridCells.Fixed(cols),
            state = grid,
            modifier = Modifier.fillMaxSize().testTag("map"),
            contentPadding = PaddingValues(start = side, end = side, bottom = barH + 34.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // the scene goes from edge to edge, wider than the grid's side margins
            item(span = { GridItemSpan(cols) }) { Box(Modifier.requiredWidth(w)) { Hero(heroH, w, greet, event, onParent) } }
            item(span = { GridItemSpan(cols) }) { Box(contentAlignment = Alignment.Center) { StatCard(child, Modifier.widthIn(max = 900.dp).offset(y = (-22).dp)) } }
            // today's short lesson, chosen for this child (new things, reviews of mistakes, easy wins)
            item(span = { GridItemSpan(cols) }) {
                val src = remember { MutableInteractionSource() }
                Box(contentAlignment = Alignment.Center) { Row(
                    Modifier.widthIn(max = 900.dp).offset(y = (-14).dp).squish(src).fillMaxWidth().heightIn(min = 60.dp)
                        .shadow(8.dp, RoundedCornerShape(30.dp), ambientColor = C.Plum, spotColor = C.Plum)
                        .clip(RoundedCornerShape(30.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF9E8BF0), Color(0xFF7A62D8))))
                        .clickable(interactionSource = src, indication = androidx.compose.foundation.LocalIndication.current) {
                            com.maryamworld.app.Sfx.play(com.maryamworld.app.Sfx.S.TAP); onDaily()
                        }.testTag("daily").padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
                ) {
                    Text("▶", color = Color.White, fontSize = 22.sp)
                    Spacer(Modifier.width(10.dp))
                    Text("العب مع مريم", color = Color.White, fontSize = 22.sp, fontFamily = Display)
                } }
            }
            // the kindergarten: one wide card, first thing after "play with Maryam"
            item(key = "kinder", span = { GridItemSpan(cols) }) { zone("kinder").let { z -> ZoneCard(z, true, w - side * 2) { onZone(z) } } }
            ZONE_GROUPS.forEach { g ->
                item(key = g.title, span = { GridItemSpan(cols) }) {
                    Text(g.title, color = C.Head, fontSize = 21.sp, fontFamily = Display, modifier = Modifier.padding(top = 8.dp, start = 4.dp).testTag("group_title"))
                }
                g.zones.forEachIndexed { i, id ->
                    val z = zone(id)
                    // the last card of a shelf fills the row, so there are no holes
                    val span = if (i == g.zones.lastIndex) cols - i % cols else 1
                    item(key = id, span = { GridItemSpan(span) }) {
                        val open = vm.zoneOpen(z, child.stars)
                        ZoneCard(z, open, cardW * span + 12.dp * (span - 1)) { if (open) onZone(z) else onLocked(z) }
                    }
                }
            }
        }

        BottomBar(
            Modifier.align(Alignment.BottomCenter), barH, small = child.age == AgeGroup.A2_3,
            onAlbum = onAlbum, onDraw = onDraw, onHome = { scope.launch { grid.animateScrollToItem(0) } },
            onReading = onReading, onDaily = onDaily, onStories = onStories,
        )
    }
}

/** The sunny top of the home screen. Maryam stands on the left, the title on the right (RTL). */
@Composable
private fun Hero(h: Dp, w: Dp, greet: String, event: MaryamEvent, onParent: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(h).clipToBounds().testTag("hero")) {
        Scenery(Modifier.fillMaxSize())
        // Maryam: always the same Maryam, with a white sticker edge so she sits well on the drawing
        MaryamCharacter(event.mood, h * .96f, Modifier.align(Alignment.BottomEnd).padding(end = w * .02f), sticker = true)
        Pic("books", (h * .26f).coerceAtMost(86.dp), Modifier.align(Alignment.BottomEnd).padding(bottom = 4.dp))
        Column(
            Modifier.align(Alignment.TopStart).padding(start = if (w > 700.dp) 40.dp else 14.dp, top = h * .08f).widthIn(max = w * .56f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // the title fits the scene both ways: by its width and by its height (a short, wide scene on tablets and folds)
            val big = minOf(w.value * .1f, h.value * .16f).coerceIn(26f, 76f).sp
            Box {
                Text(
                    "عالم مريم\nالتعليمي", textAlign = TextAlign.Center, lineHeight = big * 1.18f,
                    style = TextStyle(
                        fontSize = big, fontFamily = Display,
                        shadow = androidx.compose.ui.graphics.Shadow(Color.White, Offset(0f, 5f), 3f),
                        brush = Brush.horizontalGradient(listOf(Color(0xFF6B4FD8), Color(0xFF9B5BE8), Color(0xFFFF5FA8))),
                    ),
                )
                Pic("star", (big.value * .8f).dp, Modifier.align(Alignment.TopStart).offset(x = -(big.value * .55f).dp, y = -(big.value * .35f).dp))
            }
            Box(Modifier.padding(top = 2.dp).width((big.value * 3.2f).dp).height(6.dp).clip(CircleShape)
                .background(Brush.horizontalGradient(listOf(C.Sun, C.Peach))))
            Text(
                greet, maxLines = 3, textAlign = TextAlign.Center, color = C.Ink,
                fontSize = minOf(w.value * .036f, h.value * .065f).coerceIn(13f, 22f).sp, lineHeight = minOf(w.value * .05f, h.value * .09f).coerceIn(18f, 30f).sp,
                modifier = Modifier.padding(top = 10.dp).shadow(4.dp, RoundedCornerShape(22.dp), ambientColor = C.Plum, spotColor = C.Plum)
                    .clip(RoundedCornerShape(22.dp)).background(Color.White.copy(alpha = .94f))
                    .padding(horizontal = 14.dp, vertical = 6.dp).testTag("maryam_text"),
            )
        }
        // the parents' corner, behind the PIN
        Box(
            Modifier.align(Alignment.TopEnd).padding(12.dp).size(50.dp).shadow(6.dp, CircleShape, ambientColor = C.Plum, spotColor = C.Plum)
                .clip(CircleShape).background(Brush.verticalGradient(listOf(Color(0xFF8E7CDB), Color(0xFF6B5BC4))))
                .clickable(onClickLabel = "ولي الأمر") { onParent() }.testTag("parent_lock")
                .semantics { contentDescription = "ولي الأمر" },
            contentAlignment = Alignment.Center,
        ) { Text("⚙️", fontSize = 24.sp) }
    }
}

/** Sky, sun, clouds, hills, a little castle and trees, drawn (no picture to load, sharp on every screen). */
@Composable
private fun Scenery(modifier: Modifier) {
    Canvas(modifier) {
        val W = size.width; val H = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFFB9E0FF), Color(0xFFDDF0FF), Color(0xFFEFF8FF))))
        // sun
        drawCircle(Color(0x55FFE07A), radius = H * .16f, center = Offset(W * .42f, H * .16f))
        drawCircle(Color(0xFFFFD45C), radius = H * .09f, center = Offset(W * .42f, H * .16f))
        // clouds
        fun cloud(x: Float, y: Float, s: Float) {
            drawCircle(Color.White, s * .5f, Offset(x, y)); drawCircle(Color.White, s * .38f, Offset(x - s * .55f, y + s * .12f))
            drawCircle(Color.White, s * .42f, Offset(x + s * .55f, y + s * .1f)); drawRect(Color.White, Offset(x - s * .6f, y + s * .1f), Size(s * 1.2f, s * .4f))
        }
        cloud(W * .62f, H * .12f, H * .14f); cloud(W * .14f, H * .3f, H * .1f); cloud(W * .9f, H * .42f, H * .09f)
        // castle far away (right side in the picture)
        val cx = W * .53f; val cb = H * .74f; val cw = H * .2f
        val pink = Color(0xFFF7C6DC); val roof = Color(0xFFE58BB8)
        drawRect(pink, Offset(cx - cw / 2, cb - H * .18f), Size(cw, H * .18f))
        for (t in listOf(-1, 1)) {
            val tx = cx + t * cw * .6f
            drawRect(pink, Offset(tx - cw * .18f, cb - H * .25f), Size(cw * .36f, H * .25f))
            drawPath(Path().apply { moveTo(tx - cw * .24f, cb - H * .25f); lineTo(tx, cb - H * .35f); lineTo(tx + cw * .24f, cb - H * .25f); close() }, roof)
        }
        drawPath(Path().apply { moveTo(cx - cw * .3f, cb - H * .18f); lineTo(cx, cb - H * .3f); lineTo(cx + cw * .3f, cb - H * .18f); close() }, roof)
        drawRect(Color(0xFFB06A98), Offset(cx - cw * .1f, cb - H * .08f), Size(cw * .2f, H * .08f))
        // hills
        drawOval(Color(0xFFB8E69A), Offset(-W * .2f, H * .62f), Size(W * .9f, H * .7f))
        drawOval(Color(0xFFA6DD86), Offset(W * .35f, H * .68f), Size(W * .9f, H * .6f))
        drawOval(Color(0xFF94D474), Offset(-W * .1f, H * .82f), Size(W * 1.2f, H * .5f))
        // trees
        fun tree(x: Float, s: Float) {
            drawRect(Color(0xFF9A6B4A), Offset(x - s * .08f, H * .8f - s * .5f), Size(s * .16f, s * .5f))
            drawCircle(Color(0xFF6CC26A), s * .36f, Offset(x, H * .8f - s * .7f)); drawCircle(Color(0xFF7CD17A), s * .28f, Offset(x - s * .22f, H * .8f - s * .55f))
            drawCircle(Color(0xFF5BB45B), s * .26f, Offset(x + s * .24f, H * .8f - s * .56f))
        }
        tree(W * .97f, H * .3f); tree(W * .04f, H * .34f)
    }
}

/** Hello, stars and level. */
@Composable
private fun StatCard(child: Child, modifier: Modifier) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 84.dp)
            .shadow(10.dp, RoundedCornerShape(30.dp), ambientColor = C.Plum, spotColor = C.Plum)
            .clip(RoundedCornerShape(30.dp)).background(Color.White).padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("stat_card"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(Modifier.weight(1.25f), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(58.dp).clip(CircleShape).background(Brush.verticalGradient(listOf(Color(0xFFEDE7FB), Color(0xFFD9CCFF))))
                    .border(3.dp, Color(0xFFC9B8FF), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                // Maryam's own face, the same picture as everywhere else in the app
                Image(painterResource(com.maryamworld.app.R.drawable.maryam_face), contentDescription = "مريم",
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
            }
            Spacer(Modifier.width(8.dp))
            Text("مرحباً يا ${child.name} 💜", color = C.Ink, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 22.sp, maxLines = 2)
        }
        Box(Modifier.width(2.dp).height(46.dp).background(C.Line))
        Row(Modifier.weight(.9f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Pic("star", 34.dp)
            Spacer(Modifier.width(6.dp))
            Column {
                Text("نجومي", color = C.Soft, fontSize = 13.sp)
                Text(child.stars.toString(), color = C.Ink, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.testTag("stars"))
            }
        }
        Box(Modifier.width(2.dp).height(46.dp).background(C.Line))
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Text("🏆", fontSize = 26.sp)
            Spacer(Modifier.width(6.dp))
            Column {
                Text("مستواي", color = C.Soft, fontSize = 13.sp)
                Text(levelName(child.stars, child.isGirl), color = C.Ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 19.sp, maxLines = 2,
                    modifier = Modifier.testTag("level"))
            }
        }
    }
}

private val gray = ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(.25f) })

@Composable
private fun ZoneCard(z: Zone, open: Boolean, cardW: Dp, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val (c1, c2) = cardColors[z.id] ?: (z.tint to z.tint)
    val icon = (cardW * .3f).coerceIn(44.dp, 84.dp)
    val roomy = cardW >= 210.dp
    val shape = RoundedCornerShape(26.dp)
    Box(
        Modifier.fillMaxWidth().squish(src)
            .shadow(6.dp, shape, ambientColor = c2, spotColor = c2)
            .clip(shape)
            .background(if (open) Brush.linearGradient(listOf(c1, c2)) else Brush.linearGradient(listOf(Color(0xFFF1EEF4), Color(0xFFE3DFEA))))
            .border(2.dp, Color.White.copy(alpha = .7f), shape)
            .clickable(interactionSource = src, indication = androidx.compose.foundation.LocalIndication.current, onClick = onClick)
            .testTag("zone_${z.id}")
            .defaultMinSize(minHeight = (icon + 30.dp).coerceAtLeast(92.dp)),
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(z.icon), contentDescription = null, colorFilter = if (open) null else gray, modifier = Modifier.size(icon))
            Spacer(Modifier.width(8.dp))
            Column(Modifier.weight(1f)) {
                Text(z.title, color = C.Ink, fontSize = (cardW.value / 11.5f).coerceIn(15f, 22f).sp, fontFamily = Display, lineHeight = 26.sp)
                Text(if (open) z.subtitle else "🔒 تُفتح عند ${z.starsNeeded} نجوم", color = Color(0xFF5E5A82),
                    fontSize = (cardW.value / 15f).coerceIn(12f, 16f).sp, lineHeight = 18.sp)
            }
            if (roomy) Box(Modifier.padding(start = 6.dp).size(32.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                Text("‹", color = Color(0xFF6B5BC4), fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** The favourite places, always at hand. The house in the middle scrolls back to the top. */
@Composable
private fun BottomBar(
    modifier: Modifier, h: Dp, small: Boolean, onAlbum: () -> Unit, onDraw: () -> Unit, onHome: () -> Unit,
    onReading: () -> Unit, onDaily: () -> Unit, onStories: () -> Unit,
) {
    Box(modifier.fillMaxWidth().height(h + 22.dp)) {
        Row(
            Modifier.align(Alignment.BottomCenter).widthIn(max = 760.dp).fillMaxWidth().height(h).padding(horizontal = 10.dp)
                .shadow(14.dp, RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp), ambientColor = C.Plum, spotColor = C.Plum)
                .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)).background(Color.White).testTag("bottom_bar"),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BarItem(com.maryamworld.app.R.drawable.nav_album, "ملصقاتي", "album_open", onAlbum)
            BarItem(com.maryamworld.app.R.drawable.nav_draw, "ارسم", "draw_open", onDraw)
            Spacer(Modifier.weight(1f))
            if (small) BarItem(com.maryamworld.app.R.drawable.nav_play, "العب", "bar_play", onDaily) else BarItem(com.maryamworld.app.R.drawable.nav_reading, "القراءة", "bar_reading", onReading)
            BarItem(com.maryamworld.app.R.drawable.nav_stories, "الحكايات", "bar_stories", onStories)
        }
        Column(
            Modifier.align(Alignment.TopCenter).size(76.dp).shadow(10.dp, CircleShape, ambientColor = C.Plum, spotColor = C.Plum)
                .clip(CircleShape).background(Color.White).padding(5.dp).clip(CircleShape)
                .background(Brush.verticalGradient(listOf(Color(0xFF9E8BF0), Color(0xFF6B5BC4))))
                .clickable(onClickLabel = "الرئيسية") { onHome() }.testTag("bar_home"),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
        ) {
            Image(painterResource(com.maryamworld.app.R.drawable.nav_home), contentDescription = null, modifier = Modifier.size(34.dp))
            Text("الرئيسية", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, lineHeight = 13.sp)
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.BarItem(@androidx.annotation.DrawableRes icon: Int, label: String, tag: String, onClick: () -> Unit) {
    Column(
        Modifier.weight(1f).fillMaxHeight().clickable(onClickLabel = label) { com.maryamworld.app.Sfx.play(com.maryamworld.app.Sfx.S.TAP); onClick() }
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        Image(painterResource(icon), contentDescription = null, modifier = Modifier.size(38.dp))
        Text(label, color = C.Ink, fontSize = 13.sp, maxLines = 1, lineHeight = 15.sp)
    }
}
