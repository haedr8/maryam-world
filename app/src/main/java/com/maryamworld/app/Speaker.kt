package com.maryamworld.app

import android.content.Context
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale

/**
 * Speaks Arabic and English.
 * 1. If a recorded file exists in assets/audio/<lang>/<key>.mp3 it is played (best quality, offline).
 * 2. Otherwise the phone's text-to-speech is used.
 * Only one sound plays at a time: every new sound stops the previous one.
 */
class Speaker(context: Context) {
    private val app = context.applicationContext
    private var tts: TextToSpeech? = null
    private var ready = false
    private var player: MediaPlayer? = null
    var enabled = true
    var arabicAvailable = false; private set
    var englishAvailable = false; private set
    private val assetCache = HashMap<String, Set<String>>()
    private var onDone: (() -> Unit)? = null
    private var onWord: ((Int, Int) -> Unit)? = null

    init {
        runCatching {
            tts = TextToSpeech(app) { status ->
                ready = status == TextToSpeech.SUCCESS
                if (ready) {
                    arabicAvailable = isOk(tts?.isLanguageAvailable(Locale("ar")))
                    englishAvailable = isOk(tts?.isLanguageAvailable(Locale.US))
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(id: String?) {}
                        override fun onDone(id: String?) { val d = onDone; onDone = null; d?.let { main(it) } }
                        @Deprecated("Deprecated in Java")
                        override fun onError(id: String?) { val d = onDone; onDone = null; d?.let { main(it) } }
                        override fun onRangeStart(id: String?, start: Int, end: Int, frame: Int) {
                            onWord?.let { cb -> main { cb(start, end) } }
                        }
                    })
                }
            }
        }
    }

    private fun isOk(r: Int?) = r != null && r >= TextToSpeech.LANG_AVAILABLE
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private fun main(f: () -> Unit) = handler.post(f)

    private fun hasAsset(lang: String, key: String): Boolean {
        val set = assetCache.getOrPut(lang) { runCatching { app.assets.list("audio/$lang")?.toSet() }.getOrNull() ?: emptySet() }
        return "$key.mp3" in set
    }

    /** True when a recorded file will be played for this sentence (no word timing from recordings). */
    fun hasRecording(lang: String, key: String?, text: String = ""): Boolean =
        enabled && (listOfNotNull(key, com.maryamworld.app.content.VoiceLines.keyFor(lang, text)).any { hasAsset(lang, it) } || piecesFor(lang, text) != null)

    /** The sentence as recorded pieces (all files present), or null. */
    private fun piecesFor(lang: String, text: String): List<String>? {
        if (text.isBlank()) return null
        val p = com.maryamworld.app.content.VoiceLines.pieces(lang, text) ?: return null
        if (!p.all { (l, k) -> hasAsset(l, k) }) return null
        return p.map { (l, k) -> "audio/$l/$k.mp3" }
    }

    /** Word highlighting (onRangeStart) exists from Android 8; older phones get null callbacks. */
    val supportsWordTracking get() = Build.VERSION.SDK_INT >= 26

    fun say(text: String, lang: String = "ar", key: String? = null, onWord: ((Int, Int) -> Unit)? = null, done: (() -> Unit)? = null) {
        stop()
        // the given key first, then the key of the same sentence (one recording can serve two places)
        val k = listOfNotNull(key, com.maryamworld.app.content.VoiceLines.keyFor(lang, text)).firstOrNull { hasAsset(lang, it) }
        val pieces = if (k == null) piecesFor(lang, text) else null
        // The emulator tests collect these lines: every sentence that has no recording yet.
        if (k == null && pieces == null && text.isNotBlank()) Log.i("MaryamVoice", "no-recording [$lang] ${text.trim()}")
        if (!enabled) { done?.invoke(); return }
        if (k != null) { playAsset("audio/$lang/$k.mp3", done); return }
        if (pieces != null) { playChain(pieces, ++chain, done); return }
        val t = tts
        if (!ready || t == null) { done?.invoke(); return }
        this.onDone = done
        this.onWord = onWord
        runCatching {
            t.language = if (lang == "ar") Locale("ar") else Locale.US
            t.setSpeechRate(if (lang == "ar") 0.85f else 0.8f)
            t.setPitch(1.15f)
            t.speak(text, TextToSpeech.QUEUE_FLUSH, Bundle(), "u${System.nanoTime()}")
        }.onFailure { val d = onDone; onDone = null; d?.invoke() }
    }

    /** True when assets/sounds/<id>.mp3 exists (real animal sound). */
    fun hasSound(id: String): Boolean {
        val set = assetCache.getOrPut("sounds") { runCatching { app.assets.list("sounds")?.toSet() }.getOrNull() ?: emptySet() }
        return "$id.mp3" in set
    }

    /** Plays the animal's own sound (stops anything else). */
    fun playSound(id: String, done: (() -> Unit)? = null) {
        stop()
        if (!enabled || !hasSound(id)) { done?.invoke(); return }
        playAsset("sounds/$id.mp3", done)
    }

    /** Plays a children's song from assets/songs/<id>.mp3 (stops anything else). */
    fun playSong(id: String, fromMs: Int = 0, done: (() -> Unit)? = null) {
        stop()
        if (!enabled) { done?.invoke(); return }
        playAsset("songs/$id.mp3", done)
        if (fromMs > 0) runCatching { player?.seekTo(fromMs) }
    }

    /** Where the sound that is playing now has got to (0 when nothing plays). */
    val positionMs: Int get() = runCatching { player?.currentPosition }.getOrNull() ?: 0

    private var chain = 0

    /** Plays the pieces one after another; a newer sound (or stop) breaks the chain. */
    private fun playChain(paths: List<String>, id: Int, done: (() -> Unit)?) {
        if (id != chain) return
        if (paths.isEmpty()) { done?.invoke(); return }
        playAsset(paths.first()) { playChain(paths.drop(1), id, done) }
    }

    private fun playAsset(path: String, done: (() -> Unit)?) {
        runCatching {
            val fd = app.assets.openFd(path)
            player = MediaPlayer().apply {
                setDataSource(fd.fileDescriptor, fd.startOffset, fd.length); fd.close()
                setOnCompletionListener { release(); if (player === it) player = null; done?.invoke() }
                prepare(); start()
            }
        }.onFailure { done?.invoke() }
    }

    fun stop() {
        chain++
        onDone = null; onWord = null
        runCatching { tts?.stop() }
        runCatching { player?.stop(); player?.release() }
        player = null
    }

    fun shutdown() { stop(); runCatching { tts?.shutdown() }; tts = null }
}
