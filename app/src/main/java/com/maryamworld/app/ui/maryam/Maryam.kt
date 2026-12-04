package com.maryamworld.app.ui.maryam

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.maryamworld.app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Maryam's official expressions (one PNG/WebP each, transparent background). */
enum class MaryamMood(@DrawableRes val res: Int, val label: String) {
    WAVE(R.drawable.maryam_wave, "مريم تلوّح وترحّب"),
    HAPPY(R.drawable.maryam_happy, "مريم فرحانة"),
    CLAP(R.drawable.maryam_clap, "مريم تصفّق"),
    SURPRISED(R.drawable.maryam_surprised, "مريم مندهشة"),
    THINKING(R.drawable.maryam_thinking, "مريم تفكّر"),
    SLEEPY(R.drawable.maryam_sleepy, "مريم نعسانة"),
    SAD(R.drawable.maryam_sad, "مريم حزينة قليلاً"),
    WINK_THUMB(R.drawable.maryam_wink_thumb, "مريم تغمز وترفع إبهامها"),
    EXPLAIN(R.drawable.maryam_explain, "مريم تشرح"),
    EXCITED(R.drawable.maryam_excited, "مريم متحمسة"),
    CUDDLE(R.drawable.maryam_cuddle, "مريم تحضن دبدوبها"),

    /** Kept in the files only. Never linked to a child's answer: Maryam is never angry at the child. */
    GRUMPY(R.drawable.maryam_grumpy, "مريم زعلانة"),
}

/**
 * Things that happen in the app. Maryam only changes face because of one of these –
 * never at random.
 */
enum class MaryamEvent(val mood: MaryamMood, val reactionMs: Long?) {
    AppOpened(MaryamMood.WAVE, null),             // 9. welcome when the app opens
    Correct(MaryamMood.HAPPY, 2200),              // 1. child succeeds
    LessonComplete(MaryamMood.CLAP, 3000),        // 2. a lesson is finished
    Discovery(MaryamMood.SURPRISED, 2500),        // 3. something new is discovered
    Question(MaryamMood.THINKING, null),          // 4. a question or puzzle is asked
    Bedtime(MaryamMood.SLEEPY, null),             // 5. bedtime stories
    Wrong(MaryamMood.SAD, 1600),                  // 6. gentle sadness, then encouragement
    Achievement(MaryamMood.WINK_THUMB, 2500),     // 7. star / badge / achievement
    Explaining(MaryamMood.EXPLAIN, null),         // 8. during a lesson
    BigReward(MaryamMood.EXCITED, 3000),          //    new area or new character unlocked
    StoryEnd(MaryamMood.CUDDLE, null),            //    "تصبح على خير" at the end of a bedtime story
    Resting(MaryamMood.SLEEPY, null),             //    daily play time is over
}

/** What Maryam says to encourage after the short sad face of a wrong answer. */
fun encourageAfterWrong(girl: Boolean) = if (girl) "لا بأس يا بطلة، لنحاول مرة أخرى!" else "لا بأس يا بطل، لنحاول مرة أخرى!"

/**
 * Holds Maryam's current face for one screen.
 * - [base] is the screen's calm face (e.g. EXPLAIN in a lesson, SLEEPY at bedtime).
 * - [react] shows a short reaction (happy, sad, clap...) and then goes back to [base].
 * - After a wrong answer she goes back to THINKING, i.e. "let's try again", never stays sad.
 */
@Stable
class MaryamController(initial: MaryamEvent, private val scope: CoroutineScope) {
    var mood by mutableStateOf(initial.mood)
        private set
    private var base = initial.mood
    private var job: Job? = null

    fun setBase(event: MaryamEvent) {
        base = event.mood
        if (job?.isActive != true) mood = base
    }

    fun react(event: MaryamEvent) {
        job?.cancel()
        when (event) {
            MaryamEvent.Correct -> com.maryamworld.app.Sfx.play(com.maryamworld.app.Sfx.S.CORRECT)
            MaryamEvent.Wrong -> com.maryamworld.app.Sfx.play(com.maryamworld.app.Sfx.S.WRONG)
            MaryamEvent.Achievement -> com.maryamworld.app.Sfx.play(com.maryamworld.app.Sfx.S.STAR)
            MaryamEvent.LessonComplete, MaryamEvent.BigReward -> {
                com.maryamworld.app.Sfx.play(com.maryamworld.app.Sfx.S.WIN)
                com.maryamworld.app.ui.common.Celebrate.fire()
            }
            else -> {}
        }
        val ms = event.reactionMs
        if (ms == null) { setBase(event); return }
        mood = event.mood
        job = scope.launch {
            delay(ms)
            mood = if (event == MaryamEvent.Wrong) MaryamMood.THINKING else base
        }
    }
}

@Composable
fun rememberMaryam(initial: MaryamEvent): MaryamController {
    val scope = rememberCoroutineScope()
    return remember { MaryamController(initial, scope) }
}

/**
 * Draws Maryam. Only one expression is ever visible: the old face fades out first,
 * then the new one fades and pops in.
 */
@Composable
fun MaryamCharacter(mood: MaryamMood, height: Dp, modifier: Modifier = Modifier, sticker: Boolean = false) {
    AnimatedContent(
        targetState = mood,
        transitionSpec = {
            (fadeIn(tween(220, delayMillis = 160)) + scaleIn(tween(260, delayMillis = 160), initialScale = .92f))
                .togetherWith(fadeOut(tween(150)))
        },
        contentAlignment = Alignment.BottomCenter,
        label = "maryam",
        modifier = modifier,
    ) { m ->
        // Maryam breathes gently while she waits, so she feels alive (her drawing itself never changes)
        val t = androidx.compose.animation.core.rememberInfiniteTransition(label = "breath")
        val k by t.animateFloat(
            1f, 1.022f,
            androidx.compose.animation.core.infiniteRepeatable(tween(1700, easing = androidx.compose.animation.core.FastOutSlowInEasing), androidx.compose.animation.core.RepeatMode.Reverse),
            label = "k",
        )
        Box(contentAlignment = Alignment.BottomCenter) {
            // on a drawn scene: a soft shadow of her shape under the white sticker edge, so she stands out like a sticker
            if (sticker) Image(
                painter = painterResource(m.res), contentDescription = null,
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color(0x33452F8F)),
                modifier = Modifier.height(height).width(height * 340f / 430f)
                    .graphicsLayer { translationX = -6f * density; translationY = 3f * density; scaleY = k; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(.5f, 1f) },
            )
            Image(
                painter = painterResource(m.res),
                contentDescription = m.label,
                modifier = Modifier.height(height).width(height * 340f / 430f)
                    .graphicsLayer { scaleY = k; scaleX = 2f - k * .5f - .5f; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(.5f, 1f) }
                    .testTag("maryam_img"),
            )
        }
    }
}

/** Default height for Maryam next to a speech bubble. */
val MaryamSmall = 130.dp
