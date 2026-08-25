package com.culturaraiz.tv.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

class TvPlayerController(context: Context) {

    val player: ExoPlayer = ExoPlayer.Builder(context).build()

    private var loadedUrl: String? = null

    fun load(url: String?) {
        if (url == null || url == loadedUrl) return

        loadedUrl = url
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
    }

    fun play() {
        player.play()
    }

    fun pause() {
        player.pause()
    }

    fun stop() {
        player.pause()
        player.seekTo(0)
    }

    fun release() {
        player.release()
    }
}
