
package com.example.presetcam.playback

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.example.presetcam.video.VideoRepository
import kotlinx.coroutines.*

@OptIn(UnstableApi::class)
class VideoPlayerManager(
    context: Context
) {

    private val repository = VideoRepository(context)

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.Main.immediate
    )

    private val attributes = AudioAttributes.Builder()
        .setUsage(C.USAGE_MEDIA)
        .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
        .build()

    val player: ExoPlayer = ExoPlayer.Builder(context)
        .setAudioAttributes(attributes, true)
        .setHandleAudioBecomingNoisy(true)
        .setWakeMode(C.WAKE_MODE_LOCAL)
        .build()

    private val listener = object : Player.Listener {

        override fun onEvents(
            player: Player,
            events: Player.Events
        ) {
            checkpoint()
        }
    }

    init {

        player.repeatMode = if (repository.loop) {
            Player.REPEAT_MODE_ONE
        } else {
            Player.REPEAT_MODE_OFF
        }

        player.volume = if (repository.muted) {
            0f
        } else {
            1f
        }

        player.setPlaybackSpeed(repository.speed)

        restore()

        player.addListener(listener)

        scope.launch {

            while (isActive) {

                delay(2000L)

                if (player.isPlaying) {
                    checkpoint()
                }
            }
        }
    }

    private fun restore() {

        val saved = repository.currentUri ?: return

        val uri = Uri.parse(saved)

        if (uri.scheme != "content") return

        player.setMediaItem(
            createItem(uri),
            repository.position
        )

        player.prepare()

        // Autoplay is requested by the visible Activity's
        // controller after connection.
    }

    fun checkpoint() {

        val item = player.currentMediaItem ?: return

        val uri = item.localConfiguration
            ?.uri
            ?.toString()
            ?: return

        if (repository.currentUri != uri) {
            repository.select(uri)
        }

        val ended =
            player.playbackState == Player.STATE_ENDED

        repository.savePlayback(
            uri = uri,

            position = if (ended) {
                0L
            } else {
                player.currentPosition
            },

            playing = player.playWhenReady &&
                    !ended &&
                    player.playerError == null,

            loop = player.repeatMode ==
                    Player.REPEAT_MODE_ONE,

            muted = player.volume == 0f,

            speed = player.playbackParameters.speed
        )
    }

    fun release() {

        checkpoint()

        scope.cancel()

        player.removeListener(listener)

        player.release()
    }

    companion object {

        fun createItem(uri: Uri): MediaItem {

            return MediaItem.Builder()
                .setMediaId(uri.toString())
                .setUri(uri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("Preset Video")
                        .setArtist("PresetCam Studio")
                        .build()
                )
                .build()
        }
    }
}
