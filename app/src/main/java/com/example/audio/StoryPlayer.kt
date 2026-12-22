package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.domain.SakinaStory
import com.example.domain.StoriesCatalog

/**
 * Plays his recorded bedtime stories from assets. Silent until StoriesCatalog.AUDIO_READY is true,
 * so shipping the names now changes nothing until the files exist.
 */
object StoryPlayer {

    var playingStoryId by mutableStateOf<String?>(null)
        private set

    private var player: MediaPlayer? = null

    fun toggle(context: Context, story: SakinaStory) {
        if (!StoriesCatalog.AUDIO_READY) return
        val asset = story.audioAsset ?: return
        val current = player
        if (current != null && playingStoryId == story.id) {
            runCatching {
                if (current.isPlaying) {
                    current.pause()
                    playingStoryId = null
                } else {
                    current.start()
                    playingStoryId = story.id
                }
            }
            return
        }
        stop()
        // A voice over a sound bed sounds muddy, so the mixer steps aside.
        runCatching { SakinaAudioController.stopAll(context) }
        runCatching {
            val afd = context.assets.openFd(asset)
            val mp = MediaPlayer()
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            mp.isLooping = false
            mp.setOnCompletionListener { playingStoryId = null }
            mp.prepare()
            mp.start()
            player = mp
            playingStoryId = story.id
        }
    }

    fun stop() {
        runCatching { player?.stop() }
        runCatching { player?.release() }
        player = null
        playingStoryId = null
    }
}
