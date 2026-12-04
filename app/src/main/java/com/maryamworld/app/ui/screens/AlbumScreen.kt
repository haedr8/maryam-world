package com.maryamworld.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.maryamworld.app.AppViewModel
import com.maryamworld.app.content.Content
import com.maryamworld.app.data.Child
import com.maryamworld.app.ui.common.Pic
import com.maryamworld.app.ui.common.arDigits
import com.maryamworld.app.ui.theme.C
import kotlinx.coroutines.delay

/** Stickers the child collects with stars: a new one every [STARS_PER_STICKER] stars. */
object Stickers {
    const val STARS_PER_STICKER = 3
    val ids = listOf(
        "lion", "rabbit", "cat", "butterfly", "giraffe", "fish", "apple", "elephant", "duck", "sunflower",
        "monkey", "kite", "dog", "turtle", "banana", "horse", "bee", "teddy", "zebra", "grapes",
        "frog", "car", "bear", "strawberry", "tiger", "ball", "camel", "rose", "cow", "airplane",
    )
    fun unlocked(stars: Int) = (stars / STARS_PER_STICKER).coerceAtMost(ids.size)
    fun starsFor(index: Int) = (index + 1) * STARS_PER_STICKER
}

private val names: Map<String, String> by lazy { Content.books.values.flatMap { it.all }.associate { it.img to it.ar } }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AlbumScreen(vm: AppViewModel, child: Child) {
    val got = Stickers.unlocked(child.stars)
    LaunchedEffect(Unit) { delay(300); vm.speaker.say("اجمع النجوم لتفتح ملصقات جديدة!") }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp).testTag("album"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("⭐ ${arDigits("${child.stars}")}   ·   ملصقاتي ${arDigits("$got")} من ${arDigits("${Stickers.ids.size}")}", style = MaterialTheme.typography.titleLarge)
        if (got < Stickers.ids.size) {
            val need = Stickers.starsFor(got) - child.stars
            LinearProgressIndicator(
                progress = { 1f - need.toFloat() / Stickers.STARS_PER_STICKER },
                modifier = Modifier.fillMaxWidth(.7f), color = C.Sun,
            )
            Text("باقي ${arDigits("$need")} ${if (need == 1) "نجمة" else "نجوم"} للملصق الجديد", style = MaterialTheme.typography.bodyMedium)
        } else Text("جمعت كل الملصقات! 🏆", style = MaterialTheme.typography.titleMedium)
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Stickers.ids.forEachIndexed { i, id ->
                val open = i < got
                val name = names[id] ?: ""
                Column(
                    Modifier.width(96.dp).shadow(if (open) 4.dp else 0.dp, RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp))
                        .background(if (open) C.White else Color(0xFFEDE9F5))
                        .clickable(onClickLabel = if (open) name else "مقفل") { if (open) vm.speaker.say(name) }
                        .padding(8.dp).testTag("sticker_$id"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Pic(id, 64.dp, description = if (open) name else null,
                        colorFilter = if (open) null else ColorFilter.tint(Color(0x33000000)))
                    Text(if (open) name else "⭐ ${arDigits("${Stickers.starsFor(i)}")}", style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                }
            }
        }
    }
}
