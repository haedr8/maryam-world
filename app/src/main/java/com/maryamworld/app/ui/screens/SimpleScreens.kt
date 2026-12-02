package com.maryamworld.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maryamworld.app.R
import com.maryamworld.app.Zone
import com.maryamworld.app.data.Child
import com.maryamworld.app.ui.components.BigButton
import com.maryamworld.app.ui.components.MaryamFace
import com.maryamworld.app.ui.theme.C

/** "Who is learning today?" – shown when there is more than one child. */
@Composable
fun KidsScreen(children: List<Child>, onPick: (Child) -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        MaryamFace(110.dp)
        Text("من سيتعلم اليوم؟", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(vertical = 12.dp))
        LazyVerticalGrid(
            GridCells.Adaptive(140.dp), contentPadding = PaddingValues(4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.testTag("kids_grid"),
        ) {
            items(children, key = { it.id }) { c ->
                Column(
                    Modifier.shadow(5.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(C.White)
                        .clickable { onPick(c) }.testTag("kid_${c.id}").padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier.size(84.dp).clip(CircleShape).background(if (c.isGirl) KidColors.Pink else KidColors.LightBlue),
                        contentAlignment = Alignment.Center,
                    ) { Text(if (c.isGirl) "👧" else "👦", fontSize = 48.sp) }
                    Text(c.name, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                    Text("★ ${c.stars}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

private object KidColors {
    val Pink = androidx.compose.ui.graphics.Color(0xFFFFE0E8)
    val LightBlue = androidx.compose.ui.graphics.Color(0xFFDCEBFF)
}

/** An area that is not built yet. It says so honestly instead of showing a fake button. */
@Composable
fun ZoneComingScreen(zone: Zone, child: Child, onBack: () -> Unit) {
    MaryamCentered(
        "${zone.icon}  ${zone.title}",
        "هذا المكان قيد البناء الآن يا ${child.name}. سيفتح قريباً إن شاء الله!",
        "رجوع إلى العالم", "zone_back", onBack,
    )
}

/** Shown when the daily time set by the parent is over. Progress is already saved. */
@Composable
fun RestScreen(child: Child?) {
    MaryamCentered(
        "وقت الراحة 🌙",
        "تعبنا اليوم يا ${child?.name ?: ""}! تعلّمنا أشياء جميلة، نكمل غداً إن شاء الله.",
        null, "rest", null,
        note = "انتهى وقت اللعب الذي حدده ولي الأمر. التقدم محفوظ.",
    )
}

@Composable
private fun MaryamCentered(title: String, text: String, button: String?, tag: String, onClick: (() -> Unit)?, note: String? = null) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp).testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Image(
            painterResource(R.drawable.maryam_full), contentDescription = "مريم", contentScale = ContentScale.Crop,
            modifier = Modifier.widthIn(max = 300.dp).fillMaxWidth(.75f).height(300.dp).clip(RoundedCornerShape(32.dp)),
        )
        Text(title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        Text(text, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        if (note != null) Text(note, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        if (button != null && onClick != null) BigButton(button, Modifier.widthIn(min = 220.dp), tag = "${tag}_btn", onClick = onClick)
    }
}
