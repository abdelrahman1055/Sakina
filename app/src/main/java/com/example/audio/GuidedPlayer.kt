package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class GuidedState(
    val sessionId: String? = null,
    val isPlaying: Boolean = false,
    val durationMs: Int = 0
)

/**
 * Plays the recorded guided sessions from assets.
 * They are decoded by the platform player, so there is no resampling step that can crackle.
 */
object GuidedPlayer {

    private var player: MediaPlayer? = null

    private val _state = MutableStateFlow(GuidedState())
    val state: StateFlow<GuidedState> = _state

    fun toggle(context: Context, session: GuidedSession) {
        if (!GuidedSessions.AUDIO_READY) return
        val current = player
        if (current != null && _state.value.sessionId == session.id) {
            runCatching {
                if (current.isPlaying) {
                    current.pause()
                    _state.value = _state.value.copy(isPlaying = false)
                } else {
                    current.start()
                    _state.value = _state.value.copy(isPlaying = true)
                }
            }
            return
        }
        play(context, session)
    }

    fun play(context: Context, session: GuidedSession) {
        if (!GuidedSessions.AUDIO_READY) return
        stop()
        // A guided voice and the tone bed together sound muddy, so the mixer steps aside.
        runCatching { SakinaAudioController.stopAll(context) }
        runCatching {
            val afd = context.assets.openFd(session.asset)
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
            mp.setOnCompletionListener { finished ->
                _state.value = GuidedState()
                runCatching { finished.release() }
                if (player === finished) player = null
            }
            mp.prepare()
            mp.start()
            player = mp
            _state.value = GuidedState(session.id, true, mp.duration)
        }
    }

    fun stop() {
        val current = player
        player = null
        _state.value = GuidedState()
        runCatching { current?.stop() }
        runCatching { current?.release() }
    }

    /** Current playback position, safe to call from the UI on every tick. */
    fun positionMs(): Int = runCatching { player?.currentPosition ?: 0 }.getOrDefault(0)
}
