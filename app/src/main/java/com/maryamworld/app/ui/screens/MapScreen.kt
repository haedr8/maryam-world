package com.maryamworld.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.maryamworld.app.ui.components.squish
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.maryamworld.app.AppViewModel
import com.maryamworld.app.ZONES
import androidx.compose.ui.unit.sp
import com.maryamworld.app.Zone
import com.maryamworld.app.data.Child
import com.maryamworld.app.ui.components.MaryamSays
import com.maryamworld.app.ui.maryam.MaryamEvent
import com.maryamworld.app.ui.theme.C

/** The world map: Maryam greets the child, then the ten areas along a sky-to-grass path. */
@Composable
fun MapScreen(vm: AppViewModel, child: Child, wide: Boolean, welcome: Boolean, onZone: (Zone) -> Unit, onLocked: (Zone) -> Unit, onDaily: () -> Unit = {}, onAlbum: () -> Unit = {}, onDraw: () -> Unit = {}) {
    // Welcome wave when the app opens (or a child is chosen); afterwards Maryam guides with her finger.
    val event = if (welcome) MaryamEvent.AppOpened else MaryamEvent.Explaining
    val greet = when {
        welcome && child.isGirl -> "أهلاً ${child.name}، هل أنتِ مستعدة لنتعلم اليوم؟"
        welcome -> "أهلاً ${child.name}، هل أنتَ مستعد لنتعلم اليوم؟"
        child.isGirl -> "اختاري مكاناً لنتعلم يا ${child.name}!"
        else -> "اختر مكاناً لنتعلم يا ${child.name}!"
    }
    val cols = if (wide) 2 else 1
    LazyVerticalGrid(
        columns = GridCells.Fixed(cols),
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFCFEBFF), Color(0xFFE6F5FF), Color(0xFFD3EFBF), Color(0xFFBFE6A4))))
            .testTag("map"),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 32.dp),
    ) {
        item(span = { GridItemSpan(cols) }) {
            MaryamSays(greet, event.mood, Modifier.padding(bottom = 10.dp))
        }
        // today's short lesson, chosen for this child (new things, reviews of mistakes, easy wins)
        item(span = { GridItemSpan(cols) }) {
            com.maryamworld.app.ui.components.BigButton(
                "▶  العب مع مريم", Modifier.fillMaxWidth().padding(bottom = 6.dp), color = C.Coral, tag = "daily",
            ) { onDaily() }
        }
        // the sticker album (bought with stars) and the drawing board, always open
        item(span = { GridItemSpan(cols) }) {
            androidx.compose.foundation.layout.Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)) {
                com.maryamworld.app.ui.components.BigButton("📒 ملصقاتي", Modifier.weight(1f), color = C.Sun, tag = "album_open") { onAlbum() }
                com.maryamworld.app.ui.components.BigButton("🎨 ارسم", Modifier.weight(1f), color = C.Mint, tag = "draw_open") { onDraw() }
            }
        }
        itemsIndexed(ZONES, key = { _, z -> z.id }) { i, z ->
            Box(
                Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = if (wide) 6.dp else 0.dp),
                contentAlignment = if (wide || i % 2 == 0) Alignment.CenterStart else Alignment.CenterEnd,
            ) {
                val open = vm.zoneOpen(z, child.stars)
                ZoneCard(z, open, Modifier.fillMaxWidth(if (wide) 1f else .84f)) { if (open) onZone(z) else onLocked(z) }
            }
        }
    }
}

@Composable
private fun ZoneCard(z: Zone, open: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val src = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    Row(
        modifier
            .squish(src)
            .widthIn(max = 520.dp)
            .shadow(6.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(if (open) C.White else Color(0xFFF2EEE8))
            .clickable(interactionSource = src, indication = androidx.compose.foundation.LocalIndication.current, onClick = onClick)
            .testTag("zone_${z.id}")
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(66.dp).clip(RoundedCornerShape(22.dp)).background(z.tint), contentAlignment = Alignment.Center) {
            Image(painterResource(z.icon), contentDescription = null, modifier = Modifier.size(46.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(z.title, style = MaterialTheme.typography.titleMedium)
            Text(if (open) z.subtitle else "🔒 تُفتح عند ${z.starsNeeded} نجوم", style = MaterialTheme.typography.bodySmall)
        }
        if (!open) Text("🔒", fontSize = 22.sp)
    }
}
