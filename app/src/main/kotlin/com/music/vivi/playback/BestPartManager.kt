package com.music.vivi.playback

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.media3.common.Player
import kotlinx.coroutines.delay

object BestPartManager {
    // 0 = Off, 30 = 30 Seconds, 60 = 60 Seconds
    var clipDurationSec by mutableIntStateOf(0)
    private var lastMediaId: String? = null
    private var clipStartMs: Long = 0L

    fun toggleMode() {
        clipDurationSec = when (clipDurationSec) {
            0 -> 30
            30 -> 60
            else -> 0
        }
        lastMediaId = null
    }

    suspend fun monitorPlayer(player: Player) {
        while (true) {
            delay(500L)
            if (clipDurationSec == 0 || !player.isPlaying) continue

            val mediaId = player.currentMediaItem?.mediaId ?: continue
            val totalDuration = player.duration

            if (totalDuration <= 0L) continue

            if (mediaId != lastMediaId) {
                lastMediaId = mediaId
                val clipMs = clipDurationSec * 1000L
                if (totalDuration > clipMs + 15000L) {
                    val highlightStart = (totalDuration * 0.30).toLong()
                    player.seekTo(highlightStart)
                    clipStartMs = highlightStart
                } else {
                    clipStartMs = player.currentPosition
                }
            } else {
                val playedMs = player.currentPosition - clipStartMs
                if (playedMs >= clipDurationSec * 1000L) {
                    lastMediaId = null
                    if (player.hasNextMediaItem()) {
                        player.seekToNextMediaItem()
                    } else {
                        player.pause()
                    }
                }
            }
        }
    }
}
