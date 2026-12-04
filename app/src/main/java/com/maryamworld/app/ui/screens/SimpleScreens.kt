package com.maryamworld.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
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
import com.maryamworld.app.data.Child
import com.maryamworld.app.ui.components.BigButton
import com.maryamworld.app.ui.maryam.MaryamCharacter
import com.maryamworld.app.ui.maryam.MaryamEvent
import com.maryamworld.app.ui.maryam.MaryamMood
import com.maryamworld.app.ui.theme.C

/** "Who is learning today?" – shown when there is more than one child. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun KidsScreen(children: List<Child>, onPick: (Child) -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        MaryamCharacter(MaryamEvent.AppOpened.mood, 170.dp)
        Text("من سيتعلم اليوم؟", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(vertical = 12.dp))
        FlowRow(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(4.dp).testTag("kids_grid"),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            children.forEach { c ->
                Column(
                    Modifier.width(150.dp).shadow(5.dp, RoundedCornerShape(26.dp)).clip(RoundedCornerShape(26.dp)).background(C.White)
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

/** Shown when the daily time set by the parent is over. Progress is already saved. */
@Composable
fun RestScreen(child: Child?) {
    MaryamCentered(
        MaryamEvent.Resting.mood,
        "وقت الراحة 🌙",
        "تعبنا اليوم يا ${child?.name ?: ""}! تعلّمنا أشياء جميلة، نكمل غداً إن شاء الله.",
        null, "rest", null,
        note = "انتهى وقت اللعب لهذا اليوم. التقدم محفوظ.",
    )
}

/** A short movement break: Maryam suggests something to do away from the screen, then the child continues. */
@Composable
fun BreakScreen(vm: com.maryamworld.app.AppViewModel, child: Child, onContinue: () -> Unit) {
    val idea = remember { vm.breakIdea }
    var left by remember { mutableIntStateOf(com.maryamworld.app.data.Wellbeing.BREAK_SECONDS) }
    LaunchedEffect(Unit) {
        com.maryamworld.app.Sfx.play(com.maryamworld.app.Sfx.S.STAR)
        delay(400)
        vm.speaker.say(com.maryamworld.app.data.Wellbeing.BREAK_TITLE, done = { vm.speaker.say(idea.text) })
        while (left > 0) { delay(1000); left-- }
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp).testTag("break_screen"),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        MaryamCharacter(MaryamEvent.Explaining.mood, 220.dp)
        Text(com.maryamworld.app.data.Wellbeing.BREAK_TITLE, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        Text(idea.emoji, fontSize = 88.sp)
        Text(idea.text, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, modifier = Modifier.testTag("break_idea"))
        if (left > 0) Text("⏳ $left", style = MaterialTheme.typography.titleMedium, color = C.Soft)
        else BigButton("نكمل اللعب ▶", Modifier.widthIn(min = 220.dp), color = C.Mint, tag = "break_continue", onClick = onContinue)
        Text("استراحة قصيرة كل ربع ساعة تريح العيون والجسم.", style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center, color = C.Soft)
    }
}

@Composable
private fun MaryamCentered(mood: MaryamMood, title: String, text: String, button: String?, tag: String, onClick: (() -> Unit)?, note: String? = null) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp).testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        MaryamCharacter(mood, 280.dp)
        Text(title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
        Text(text, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        if (note != null) Text(note, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        if (button != null && onClick != null) BigButton(button, Modifier.widthIn(min = 220.dp), tag = "${tag}_btn", onClick = onClick)
    }
}
