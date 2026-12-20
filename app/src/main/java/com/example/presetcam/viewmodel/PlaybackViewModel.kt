package com.example.presetcam.viewmodel

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.presetcam.playback.VideoPlayerManager
import com.example.presetcam.service.VideoPlaybackService
import com.example.presetcam.video.VideoRepository
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.guava.await

data class PlaybackState(

    val connected: Boolean = false,

    val hasVideo: Boolean = false,

    val playing: Boolean = false,

    val playRequested: Boolean = false,

    val buffering: Boolean = false,

    val loop: Boolean = true,

    val muted: Boolean = false,

    val speed: Float = 1f,

    val position: Long = 0L,

    val duration: Long = 0L,

    val seekable: Boolean = false,

    val hasPrevious: Boolean = false,

    val error: String? = null
)

class PlaybackViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val app = application

    private val repository = VideoRepository(application)

    private val _state = MutableStateFlow(
        PlaybackState()
    )

    val state = _state.asStateFlow()

    private val _controller =
        MutableStateFlow<MediaController?>(null)

    val controller = _controller.asStateFlow()

    private var future:
        ListenableFuture<MediaController>? = null

    private var connectionJob: Job? = null

    private var ticker: Job? = null

    private var selectJob: Job? = null

    private var wanted = false

    private var firstLaunch = true

    private var resumeAfterLoss = repository.shouldPlay

    private var pendingUri: Uri? = null

    private var lastError: String? = null

    private var generation = 0

    private val listener = object : Player.Listener {

        override fun onEvents(
            player: Player,
            events: Player.Events
        ) {
            refresh()
        }
    }

    fun connect() {

        wanted = true

        if (_controller.value?.isConnected == true) {

            refresh()

            return
        }

        if (connectionJob?.isActive == true) return

        connectionJob = viewModelScope.launch {

            var retryDelay = 1000L

            while (isActive && wanted) {

                val attempt = ++generation

                try {

                    val token = SessionToken(
                        app,
                        ComponentName(
                            app,
                            VideoPlaybackService::class.java
                        )
                    )

                    val request = MediaController.Builder(
                        app,
                        token
                    )
                        .setListener(
                            object : MediaController.Listener {

                                override fun onDisconnected(
                                    controller: MediaController
                                ) {

                                    if (
                                        attempt == generation &&
                                        wanted
                                    ) {

                                        resumeAfterLoss =
                                            _state.value.playRequested

                                        viewModelScope.launch {

                                            yield()

                                            if (
                                                attempt == generation &&
                                                wanted
                                            ) {
                                                releaseController()

                                                connectionJob = null

                                                connect()
                                            }
                                        }
                                    }
                                }
                            }
                        )
                        .buildAsync()

                    future = request

                    val player = request.await()

                    ensureActive()

                    check(
                        attempt == generation &&
                        player.isConnected
                    )

                    _controller.value = player

                    player.addListener(listener)

                    val pending = pendingUri

                    if (pending != null) {

                        pendingUri = null

                        load(pending)

                    } else if (
                        player.mediaItemCount > 0 &&
                        (
                            firstLaunch ||
                            resumeAfterLoss
                        ) &&
                        !player.playWhenReady
                    ) {

                        if (
                            player.playbackState ==
                            Player.STATE_ENDED
                        ) {
                            player.seekTo(0L)
                        }

                        if (
                            player.playbackState ==
                            Player.STATE_IDLE
                        ) {
                            player.prepare()
                        }

                        player.play()
                    }

                    firstLaunch = false

                    resumeAfterLoss = false

                    refresh()

                    startTicker()

                    return@launch

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    releaseController()

                    error(
                        "Playback service unavailable. Retrying…"
                    )

                    delay(retryDelay)

                    retryDelay = (retryDelay * 2)
                        .coerceAtMost(10000L)
                }
            }
        }
    }

    fun disconnect() {

        wanted = false

        connectionJob?.cancel()

        connectionJob = null

        // Ordinary UI disconnect should not override
        // user playback decisions from the notification.
        resumeAfterLoss = false

        releaseController()
    }

    private fun releaseController() {

        generation++

        ticker?.cancel()

        _controller.value?.removeListener(listener)

        _controller.value = null

        future?.let {

            MediaController.releaseFuture(it)
        }

        future = null

        _state.update {
            it.copy(connected = false)
        }
    }

    private fun startTicker() {

        ticker?.cancel()

        ticker = viewModelScope.launch {

            while (isActive) {

                refresh()

                delay(300L)
            }
        }
    }

    fun refresh() {

        val player = _controller.value ?: return

        if (!player.isConnected) return

        val failure = player.playerError

        if (failure != null) {

            if (lastError != failure.errorCodeName) {

                lastError = failure.errorCodeName

                error(
                    "Video unavailable or unsupported: " +
                    failure.errorCodeName
                )
            }

        } else {

            lastError = null
        }

        _state.update {

            it.copy(

                connected = true,

                hasVideo = player.mediaItemCount > 0,

                playing = player.isPlaying,

                playRequested = player.playWhenReady &&
                        player.playbackState != Player.STATE_ENDED &&
                        failure == null,

                buffering = player.playbackState ==
                        Player.STATE_BUFFERING,

                loop = player.repeatMode ==
                        Player.REPEAT_MODE_ONE,

                muted = player.volume == 0f,

                speed = player.playbackParameters.speed,

                position = player.currentPosition
                    .coerceAtLeast(0L),

                duration = player.duration
                    .coerceAtLeast(0L),

                seekable = player.isCurrentMediaItemSeekable,

                hasPrevious = repository.previousUri != null
            )
        }
    }

    fun select(uri: Uri) {

        validateAndLoad(uri, true)
    }

    fun previous() {

        val previous = repository.previousUri

        if (previous == null) {

            error("No previous video available.")

            return
        }

        validateAndLoad(
            Uri.parse(previous),
            false
        )
    }

    private fun validateAndLoad(
        uri: Uri,
        persist: Boolean
    ) {

        selectJob?.cancel()

        selectJob = viewModelScope.launch {

            try {

                withContext(Dispatchers.IO) {

                    if (persist) {
                        repository.persistAccess(uri)
                    }

                    repository.verifyReadable(uri)
                }

                if (_controller.value?.isConnected == true) {

                    load(uri)

                } else {

                    pendingUri = uri

                    if (wanted) {
                        connect()
                    }
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                error(
                    "Cannot access video. Select a readable " +
                    "local video using Files."
                )
            }
        }
    }

    private fun load(uri: Uri) {

        val player = _controller.value ?: return

        lastError = null

        player.setMediaItem(
            VideoPlayerManager.createItem(uri)
        )

        player.prepare()

        player.play()

        refresh()
    }

    fun playPause() {

        val player = _controller.value ?: return

        if (player.mediaItemCount == 0) return

        if (
            player.playWhenReady &&
            player.playbackState != Player.STATE_ENDED &&
            player.playerError == null
        ) {

            player.pause()

        } else {

            if (
                player.playbackState ==
                Player.STATE_ENDED
            ) {
                player.seekTo(0L)
            }

            if (
                player.playbackState ==
                Player.STATE_IDLE
            ) {
                player.prepare()
            }

            player.play()
        }

        refresh()
    }

    fun restart() {

        val player = _controller.value ?: return

        if (player.mediaItemCount == 0) return

        player.seekTo(0L)

        if (player.playbackState == Player.STATE_IDLE) {
            player.prepare()
        }

        player.play()

        refresh()
    }

    fun toggleLoop() {

        val player = _controller.value ?: return

        player.repeatMode = if (
            player.repeatMode == Player.REPEAT_MODE_ONE
        ) {
            Player.REPEAT_MODE_OFF
        } else {
            Player.REPEAT_MODE_ONE
        }

        refresh()
    }

    fun toggleMute() {

        val player = _controller.value ?: return

        player.volume = if (player.volume == 0f) {
            1f
        } else {
            0f
        }

        refresh()
    }

    fun speed(speed: Float) {

        if (speed !in listOf(0.5f, 1f, 1.5f, 2f)) {
            return
        }

        _controller.value?.setPlaybackSpeed(speed)

        refresh()
    }

    fun seek(position: Long) {

        val player = _controller.value ?: return

        if (
            player.duration <= 0L ||
            !player.isCurrentMediaItemSeekable
        ) return

        player.seekTo(
            position.coerceIn(0L, player.duration)
        )

        refresh()
    }

    fun stopPlayback() {

        val player = _controller.value ?: return

        player.pause()

        player.stop()

        refresh()
    }

    fun error(message: String?) {

        _state.update {
            it.copy(error = message)
        }
    }

    override fun onCleared() {

        disconnect()

        super.onCleared()
    }
}
