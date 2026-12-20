package com.example.presetcam.video

import android.content.Context
import android.content.Intent
import android.net.Uri

class VideoRepository(
    context: Context
) {

    private val app = context.applicationContext

    private val prefs = app.getSharedPreferences(
        "studio_video_repository",
        Context.MODE_PRIVATE
    )

    val currentUri: String?
        get() = prefs.getString("current", null)

    val previousUri: String?
        get() = prefs.getString("previous", null)

    val position: Long
        get() = prefs.getLong("position", 0L)
            .coerceAtLeast(0L)

    val loop: Boolean
        get() = prefs.getBoolean("loop", true)

    val muted: Boolean
        get() = prefs.getBoolean("muted", false)

    val speed: Float
        get() = prefs.getFloat("speed", 1f)
            .coerceIn(0.5f, 2f)

    val shouldPlay: Boolean
        get() = prefs.getBoolean("playing", true)

    fun persistAccess(uri: Uri) {

        require(uri.scheme == "content") {
            "Only document URIs are supported."
        }

        app.contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
    }

    fun verifyReadable(uri: Uri) {

        app.contentResolver.openFileDescriptor(
            uri,
            "r"
        )?.use {

            require(it.fileDescriptor.valid()) {
                "Video file is not readable."
            }

        } ?: error("Cannot open video file.")
    }

    @Synchronized
    fun select(uri: String) {

        val current = currentUri

        if (current == uri) return

        val obsolete = previousUri

        prefs.edit()
            .putString("previous", current)
            .putString("current", uri)
            .putLong("position", 0L)
            .putBoolean("playing", true)
            .apply()

        if (
            obsolete != null &&
            obsolete != uri &&
            obsolete != current
        ) {
            runCatching {

                app.contentResolver
                    .releasePersistableUriPermission(
                        Uri.parse(obsolete),
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
            }
        }
    }

    fun savePlayback(
        uri: String,
        position: Long,
        playing: Boolean,
        loop: Boolean,
        muted: Boolean,
        speed: Float
    ) {

        if (uri != currentUri) return

        prefs.edit()
            .putLong("position", position.coerceAtLeast(0L))
            .putBoolean("playing", playing)
            .putBoolean("loop", loop)
            .putBoolean("muted", muted)
            .putFloat("speed", speed)
            .apply()
    }
}
