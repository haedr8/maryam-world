package com.maryamworld.app

import android.content.Context
import android.media.MediaPlayer

/**
 * Quiet background music: assets/music/day.mp3 in the app and assets/music/night.mp3 for bedtime.
 * If a file is missing nothing plays. The parent can turn it off.
 */
object Music {
    private var player: MediaPlayer? = null
    private var current: String? = null
    private const val VOLUME = .16f

    /** Call often (every second is fine): starts, switches or pauses the right track. null = silence. */
    fun want(context: Context, track: String?) {
        if (track == null) { pause(); return }
        if (track == current && player != null) { runCatching { if (player?.isPlaying == false) player?.start() }; return }
        release()
        val app = context.applicationContext
        runCatching {
            val fd = app.assets.openFd("music/$track.mp3")
            player = MediaPlayer().apply {
                setDataSource(fd.fileDescriptor, fd.startOffset, fd.length); fd.close()
                isLooping = true
                setVolume(VOLUME, VOLUME)
                prepare(); start()
            }
            current = track
        }.onFailure { release(); current = track } // no file: remember, so we do not retry every second
    }

    fun pause() { runCatching { if (player?.isPlaying == true) player?.pause() } }

    fun release() { runCatching { player?.release() }; player = null; current = null }
}
