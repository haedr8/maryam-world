package com.maryamworld.app.ui.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.sin
import kotlin.random.Random

/** Fires a short burst of falling confetti over the whole screen (lesson finished, big reward). */
object Celebrate {
    var tick by mutableIntStateOf(0)
        private set
    fun fire() { tick++ }
}

private class Bit(val x: Float, val speed: Float, val delay: Float, val color: Color, val w: Float, val h: Float, val rot: Float, val spin: Float, val wobble: Float)

private val confettiColors = listOf(
    Color(0xFFFF6B6B), Color(0xFFFFC94A), Color(0xFF4ECDC4), Color(0xFF5B8DEF), Color(0xFFB07CF0), Color(0xFF7ED957), Color(0xFFFF9FD2),
)

/** Draws nothing until [Celebrate.fire] is called. Never takes touches. */
@Composable
fun ConfettiOverlay(modifier: Modifier = Modifier) {
    val tick = Celebrate.tick
    if (tick == 0) return
    val t = remember(tick) { Animatable(0f) }
    LaunchedEffect(tick) { t.animateTo(1f, tween(2600, easing = LinearEasing)) }
    val bits = remember(tick) {
        val r = Random(tick)
        List(80) {
            Bit(r.nextFloat(), .75f + r.nextFloat() * .6f, r.nextFloat() * .25f, confettiColors[r.nextInt(confettiColors.size)],
                7f + r.nextFloat() * 7f, 10f + r.nextFloat() * 10f, r.nextFloat() * 360f, (r.nextFloat() - .5f) * 900f, 2f + r.nextFloat() * 4f)
        }
    }
    val p = t.value
    if (p >= 1f) return
    Canvas(modifier.fillMaxSize()) {
        val d = density
        bits.forEach { b ->
            val q = ((p - b.delay) / (1f - b.delay)).coerceIn(0f, 1f)
            if (q <= 0f) return@forEach
            val x = (b.x + sin(q * b.wobble * 3.14f) * .04f) * size.width
            val y = (-.05f + q * b.speed * 1.25f) * size.height
            val alpha = if (q > .8f) (1f - q) / .2f else 1f
            rotate(b.rot + b.spin * q, Offset(x, y)) {
                drawRect(b.color.copy(alpha = alpha), Offset(x - b.w * d / 2, y - b.h * d / 2), Size(b.w * d, b.h * d))
            }
        }
    }
}
