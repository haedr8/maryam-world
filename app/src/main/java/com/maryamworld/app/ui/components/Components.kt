package com.maryamworld.app.ui.components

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
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawOutline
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
import com.maryamworld.app.ui.maryam.MaryamCharacter
import com.maryamworld.app.ui.maryam.MaryamMood
import com.maryamworld.app.ui.maryam.MaryamSmall
import com.maryamworld.app.ui.theme.C
import androidx.compose.material3.MaterialTheme

/** Maryam's round face (avatar). */
@Composable
fun MaryamFace(size: Dp, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.maryam_face),
        contentDescription = "مريم",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .soft(CircleShape)
            .clip(CircleShape)
            .border(4.dp, C.White, CircleShape),
    )
}

/** Maryam (with the right expression) and her speech bubble – top of every kid screen. */
@Composable
fun MaryamSays(text: String, mood: MaryamMood, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().testTag("maryam_says"), verticalAlignment = Alignment.Bottom) {
        MaryamCharacter(mood, MaryamSmall)
        Spacer(Modifier.width(6.dp))
        Text(
            text,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .weight(1f)
                .padding(bottom = 18.dp)
                .soft(RoundedCornerShape(22.dp))
                .background(C.White, RoundedCornerShape(22.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("maryam_text"),
        )
    }
}

/** A soft "squish" while pressed, so a small child feels the tap landed. Put it first in the chain. */
fun Modifier.squish(src: androidx.compose.foundation.interaction.MutableInteractionSource): Modifier = composed {
    val pressed by src.collectIsPressedAsState()
    val k by androidx.compose.animation.core.animateFloatAsState(if (pressed) .93f else 1f, label = "squish")
    graphicsLayer { scaleX = k; scaleY = k }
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
    val src = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    Box(
        modifier
            .squish(src)
            .defaultMinSize(minHeight = 58.dp)
            .shadow(if (enabled) 6.dp else 0.dp, RoundedCornerShape(24.dp), ambientColor = color, spotColor = color)
            .clip(RoundedCornerShape(24.dp))
            .background(
                if (enabled) androidx.compose.ui.graphics.Brush.verticalGradient(listOf(androidx.compose.ui.graphics.lerp(color, C.White, .2f), color))
                else androidx.compose.ui.graphics.SolidColor(color.copy(alpha = .4f)),
            )
            .clickable(interactionSource = src, indication = androidx.compose.foundation.LocalIndication.current, enabled = enabled) { com.maryamworld.app.Sfx.play(com.maryamworld.app.Sfx.S.TAP); onClick() }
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
    val src = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    Box(
        Modifier
            .squish(src)
            .size(50.dp)
            .soft(RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(C.White)
            .clickable(interactionSource = src, indication = androidx.compose.foundation.LocalIndication.current, onClick = onClick)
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
fun TopBar(title: String, stars: Int?, onBack: (() -> Unit)?, onParent: (() -> Unit)?, dark: Boolean = false, onHome: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().height(68.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (onBack != null) RoundIcon("➜", "رجوع", "back", onBack) else Spacer(Modifier.width(50.dp))
        if (onHome != null) RoundIcon("🏠", "الخريطة", "home", onHome)
        Text(
            title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center, color = if (dark) C.White else C.Head,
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
        modifier.soft(RoundedCornerShape(26.dp)).background(C.White, RoundedCornerShape(26.dp)).padding(16.dp),
    ) { content() }
}

/** Selectable pill (age group, gender...). */
@Composable
fun Chip(text: String, selected: Boolean, tag: String, onClick: () -> Unit) {
    val src = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    Box(
        Modifier
            .squish(src)
            .defaultMinSize(minWidth = 56.dp, minHeight = 48.dp)
            .then(if (selected) Modifier.soft(RoundedCornerShape(18.dp)) else Modifier)
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) C.Plum else C.White)
            .border(2.dp, if (selected) C.Plum else C.Line, RoundedCornerShape(18.dp))
            .clickable(interactionSource = src, indication = androidx.compose.foundation.LocalIndication.current, onClick = onClick)
            .testTag(tag)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) { Text(if (selected) "✓ $text" else text, color = if (selected) C.White else C.Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false) }
}

/** Text fields (child's name, PIN): rounded, white, blue while typing. */
val FieldShape = RoundedCornerShape(18.dp)
@Composable
fun fieldColors() = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
    focusedBorderColor = C.Plum, unfocusedBorderColor = C.Line,
    focusedContainerColor = C.White, unfocusedContainerColor = C.White,
    cursorColor = C.Plum, focusedLabelColor = C.Plum,
)

/**
 * The app's card edge: a soft lilac shadow under the card and a thin light outline over it.
 * Put it where the shadow used to be, before clip/background.
 */
fun Modifier.soft(shape: androidx.compose.ui.graphics.Shape, on: Boolean = true): Modifier = if (!on) this else
    this.shadow(6.dp, shape, ambientColor = C.Plum.copy(alpha = .35f), spotColor = C.Plum.copy(alpha = .35f)).drawWithContent {
        drawContent()
        drawOutline(shape.createOutline(size, layoutDirection, this), C.Line, style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
    }
