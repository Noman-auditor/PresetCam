package com.example.presetcam.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.presetcam.navigation.PreviewMode
import com.example.presetcam.settings.StudioSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class CameraState(

    val mode: PreviewMode = PreviewMode.VIDEO_CAMERA,

    val front: Boolean = false,

    val torch: Boolean = false,

    val flashAvailable: Boolean = false,

    val mirror: Boolean = false,

    val grayscale: Boolean = false,

    val fillScreen: Boolean = true,

    val error: String? = null
)

class CameraViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val settings = StudioSettings(application)

    private val _state = MutableStateFlow(

        CameraState(

            front = settings.frontCamera,

            mirror = settings.mirror,

            grayscale = settings.grayscale,

            fillScreen = settings.fillScreen
        )
    )

    val state = _state.asStateFlow()

    fun live() {

        _state.update {

            it.copy(
                mode = PreviewMode.LIVE_CAMERA,
                torch = false,
                flashAvailable = false
            )
        }
    }

    fun video() {

        _state.update {

            it.copy(
                mode = PreviewMode.VIDEO_CAMERA,
                torch = false,
                flashAvailable = false
            )
        }
    }

    fun flip() {

        val front = !_state.value.front

        settings.frontCamera = front

        _state.update {

            it.copy(
                front = front,
                torch = false,
                flashAvailable = false
            )
        }
    }

    fun flashAvailable(available: Boolean) {

        _state.update {

            it.copy(
                flashAvailable = available,
                torch = if (available) it.torch else false
            )
        }
    }

    fun toggleTorch() {

        _state.update {

            if (it.flashAvailable) {
                it.copy(torch = !it.torch)
            } else {
                it
            }
        }
    }

    fun torchOff() {

        _state.update {
            it.copy(torch = false)
        }
    }

    fun toggleMirror() {

        val value = !_state.value.mirror

        settings.mirror = value

        _state.update {
            it.copy(mirror = value)
        }
    }

    fun toggleGrayscale() {

        val value = !_state.value.grayscale

        settings.grayscale = value

        _state.update {
            it.copy(grayscale = value)
        }
    }

    fun toggleFill() {

        val value = !_state.value.fillScreen

        settings.fillScreen = value

        _state.update {
            it.copy(fillScreen = value)
        }
    }

    fun error(message: String?) {

        _state.update {
            it.copy(error = message)
        }
    }
}
