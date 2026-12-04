package com.maryamworld.app.ui.common

import android.annotation.SuppressLint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maryamworld.app.data.Child
import com.maryamworld.app.games.ShapeKind
import com.maryamworld.app.ui.theme.C
import kotlin.math.cos
import kotlin.math.sin

private val idCache = HashMap<String, Int>()

/** Content pictures are drawables named "e_<name>" (items) or "s_<name>" (scenes). */
@SuppressLint("DiscouragedApi")
@Composable
fun picRes(name: String, scene: Boolean = false): Int {
    val ctx = LocalContext.current
    val key = (if (scene) "s_" else "e_") + name
    return remember(key) { idCache.getOrPut(key) { ctx.resources.getIdentifier(key, "drawable", ctx.packageName) } }
}

@Composable
fun Pic(name: String, size: Dp, modifier: Modifier = Modifier, scene: Boolean = false, description: String? = null,
        colorFilter: androidx.compose.ui.graphics.ColorFilter? = null) {
    val id = picRes(name, scene)
    if (id != 0) Image(painterResource(id), contentDescription = description, modifier = modifier.size(size), colorFilter = colorFilter)
    else Box(modifier.size(size))
}

/** A wide scene picture (story page, manners situation): as wide as the screen allows, rounded corners. */
@Composable
fun ScenePic(name: String, modifier: Modifier = Modifier, maxWidth: Dp = 560.dp, description: String? = null) {
    val id = picRes(name, scene = true)
    if (id == 0) return
    val painter = painterResource(id)
    val ratio = painter.intrinsicSize.let { if (it.height > 0f && it.width > 0f) it.width / it.height else 16f / 9f }
    Image(
        painter, contentDescription = description, contentScale = ContentScale.Fit,
        modifier = modifier.widthIn(max = maxWidth).fillMaxWidth().aspectRatio(ratio).clip(RoundedCornerShape(20.dp)),
    )
}

@Composable
fun ColorDot(color: Long, size: Dp, modifier: Modifier = Modifier) {
    Box(modifier.size(size).clip(CircleShape).background(Color(color)).border(2.dp, Color(0xFFDDD6C8), CircleShape))
}

@Composable
fun ShapeView(shape: ShapeKind, size: Dp, modifier: Modifier = Modifier, color: Color = C.Coral) {
    Canvas(modifier.size(size)) {
        val w = this.size.width; val h = this.size.height; val m = w * .1f
        when (shape) {
            ShapeKind.CIRCLE -> drawCircle(color, radius = w / 2 - m)
            ShapeKind.SQUARE -> drawRect(color, topLeft = Offset(m, m), size = androidx.compose.ui.geometry.Size(w - 2 * m, h - 2 * m))
            ShapeKind.RECT -> drawRect(color, topLeft = Offset(m * .5f, h * .25f), size = androidx.compose.ui.geometry.Size(w - m, h * .5f))
            ShapeKind.TRIANGLE -> drawPath(Path().apply { moveTo(w / 2, m); lineTo(w - m, h - m); lineTo(m, h - m); close() }, color)
            ShapeKind.STAR -> drawPath(Path().apply {
                val cx = w / 2; val cy = h / 2 + m * .3f; val r1 = w / 2 - m; val r2 = r1 * .45f
                for (i in 0 until 10) {
                    val r = if (i % 2 == 0) r1 else r2
                    val a = Math.toRadians((i * 36 - 90).toDouble())
                    val x = cx + (r * cos(a)).toFloat(); val y = cy + (r * sin(a)).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }, color)
            ShapeKind.HEART -> drawPath(Path().apply {
                moveTo(w / 2, h * .85f)
                cubicTo(w * .05f, h * .55f, w * .1f, h * .12f, w / 2, h * .3f)
                cubicTo(w * .9f, h * .12f, w * .95f, h * .55f, w / 2, h * .85f)
                close()
            }, color)
        }
    }
}

/** Arabic-Indic digits (١٢٣) – the numbers children learn in Iraqi schools. */
fun arDigits(s: String) = s.map { if (it in '0'..'9') '٠' + (it - '0') else it }.joinToString("")

fun praise(child: Child?): String {
    val girl = child?.isGirl != false
    return listOf(
        if (girl) "أحسنتِ يا بطلة!" else "أحسنتَ يا بطل!",
        if (girl) "ممتازة!" else "ممتاز!",
        if (girl) "برافو عليكِ!" else "برافو عليك!",
    ).random()
}
