package com.maryamworld.app

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

/**
 * Short game sounds (tap, right, wrong, win...). They were made with code for this app
 * (tools/make_sfx.py), so they are free to use. They play on top of Maryam's voice.
 */
object Sfx {
    enum class S(val res: Int, val volume: Float) {
        TAP(R.raw.sfx_tap, .5f), CORRECT(R.raw.sfx_correct, .8f), WRONG(R.raw.sfx_wrong, .6f),
        WIN(R.raw.sfx_win, .8f), FLIP(R.raw.sfx_flip, .6f), STAR(R.raw.sfx_star, .7f),
    }

    private var pool: SoundPool? = null
    private val ids = HashMap<S, Int>()
    private val loaded = HashSet<Int>()
    @Volatile var enabled = true

    fun init(context: Context) {
        if (pool != null) return
        runCatching {
            val p = SoundPool.Builder().setMaxStreams(4).setAudioAttributes(
                AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
            ).build()
            p.setOnLoadCompleteListener { _, id, status -> if (status == 0) synchronized(loaded) { loaded += id } }
            S.entries.forEach { ids[it] = p.load(context.applicationContext, it.res, 1) }
            pool = p
        }
    }

    fun play(s: S) {
        if (!enabled) return
        val id = ids[s] ?: return
        if (synchronized(loaded) { id !in loaded }) return
        runCatching { pool?.play(id, s.volume, s.volume, 1, 0, 1f) }
    }
}
