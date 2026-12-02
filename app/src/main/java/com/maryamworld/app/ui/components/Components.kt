package com.maryamworld.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.maryamworld.app.R
import com.maryamworld.app.ui.theme.C
import androidx.compose.material3.MaterialTheme

/** Maryam's round face, gently bobbing so she feels alive. */
@Composable
fun MaryamFace(size: Dp, modifier: Modifier = Modifier, bob: Boolean = true) {
    val t = rememberInfiniteTransition(label = "bob")
    val y by t.animateFloat(0f, if (bob) -6f else 0f, infiniteRepeatable(tween(1200), RepeatMode.Reverse), label = "y")
    Image(
        painter = painterResource(R.drawable.maryam_face),
        contentDescription = "مريم",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .graphicsLayer { translationY = y * density }
            .size(size)
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .border(4.dp, C.White, CircleShape),
    )
}

/** Maryam with a speech bubble – used at the top of every kid screen. */
@Composable
fun MaryamSays(text: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().testTag("maryam_says"), verticalAlignment = Alignment.Bottom) {
        MaryamFace(76.dp)
        Spacer(Modifier.width(8.dp))
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .weight(1f)
                .shadow(3.dp, RoundedCornerShape(22.dp))
                .background(C.White, RoundedCornerShape(22.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
        )
    }
}

/** Big, candy-like button that is easy for small fingers (min 56dp tall). */
@Composable
fun BigButton(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = C.Blue,
    textColor: Color = C.White,
    enabled: Boolean = true,
    tag: String? = null,
    onClick: () -> Unit,
) {
    Box(
        modifier
            .defaultMinSize(minHeight = 58.dp)
            .shadow(if (enabled) 5.dp else 0.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(if (enabled) color else color.copy(alpha = .4f))
            .clickable(enabled = enabled, onClick = onClick)
            .then(if (tag != null) Modifier.testTag(tag) else Modifier)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = textColor, fontSize = 19.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

/** Round icon button for the top bar (back, parent lock). */
@Composable
fun RoundIcon(symbol: String, label: String, tag: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(50.dp)
            .shadow(3.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(C.White)
            .clickable(onClick = onClick)
            .semantics { contentDescription = label }
            .testTag(tag),
        contentAlignment = Alignment.Center,
    ) { Text(symbol, fontSize = 22.sp) }
}

@Composable
fun StarBadge(stars: Int) {
    Box(
        Modifier.clip(RoundedCornerShape(20.dp)).background(C.Sun).padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("stars"),
    ) { Text("★ $stars", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = C.Ink) }
}

@Composable
fun TopBar(title: String, stars: Int?, onBack: (() -> Unit)?, onParent: (() -> Unit)?) {
    Row(
        Modifier.fillMaxWidth().height(68.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (onBack != null) RoundIcon("➜", "رجوع", "back", onBack) else Spacer(Modifier.width(50.dp))
        Text(
            title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center,
            maxLines = 1, modifier = Modifier.weight(1f),
        )
        if (stars != null) StarBadge(stars)
        if (onParent != null) RoundIcon("🔒", "ولي الأمر", "parent_lock", onParent)
    }
}

/** White rounded card. */
@Composable
fun Card(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier.shadow(4.dp, RoundedCornerShape(26.dp)).background(C.White, RoundedCornerShape(26.dp)).padding(16.dp),
    ) { content() }
}

/** Selectable pill (age group, gender...). */
@Composable
fun Chip(text: String, selected: Boolean, tag: String, onClick: () -> Unit) {
    Box(
        Modifier
            .defaultMinSize(minHeight = 46.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) C.Ink else C.White)
            .border(2.dp, if (selected) C.Ink else Color(0xFFEEE3D2), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = if (selected) C.White else C.Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false) }
}
