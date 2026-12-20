package com.example.presetcam.service

import android.app.PendingIntent
import android.content.Intent
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.presetcam.MainActivity
import com.example.presetcam.playback.VideoPlayerManager

class VideoPlaybackService : MediaSessionService() {

    private lateinit var manager: VideoPlayerManager

    private var session: MediaSession? = null

    override fun onCreate() {

        super.onCreate()

        manager = VideoPlayerManager(this)

        val intent = Intent(
            this,
            MainActivity::class.java
        ).apply {

            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            101,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        session = MediaSession.Builder(
            this,
            manager.player
        )
            .setSessionActivity(pendingIntent)
            .build()
    }

    override fun onGetSession(
        controllerInfo: MediaSession.ControllerInfo
    ): MediaSession? {
        return session
    }

    override fun onTaskRemoved(rootIntent: Intent?) {

        manager.checkpoint()

        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {

        session?.release()

        session = null

        if (::manager.isInitialized) {
            manager.release()
        }

        super.onDestroy()
    }
}
