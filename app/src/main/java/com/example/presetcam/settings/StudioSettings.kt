package com.example.presetcam.settings

import android.content.Context

class StudioSettings(context: Context) {

    private val prefs = context.getSharedPreferences(
        "studio_settings",
        Context.MODE_PRIVATE
    )

    var mirror: Boolean
        get() = prefs.getBoolean("mirror", false)
        set(value) {
            prefs.edit().putBoolean("mirror", value).apply()
        }

    var grayscale: Boolean
        get() = prefs.getBoolean("grayscale", false)
        set(value) {
            prefs.edit().putBoolean("grayscale", value).apply()
        }

    var fillScreen: Boolean
        get() = prefs.getBoolean("fill_screen", true)
        set(value) {
            prefs.edit().putBoolean("fill_screen", value).apply()
        }

    var frontCamera: Boolean
        get() = prefs.getBoolean("front_camera", false)
        set(value) {
            prefs.edit().putBoolean("front_camera", value).apply()
        }
}
