package com.example.presetcam.ui

import android.view.TextureView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.session.MediaController
import com.example.presetcam.camera.VirtualCameraManager
import com.example.presetcam.viewmodel.CameraState

@Composable
fun VideoOutput(

    controller: MediaController,

    state: CameraState
) {

    val manager = remember {

        VirtualCameraManager()
    }

    AndroidView(

        modifier = Modifier.fillMaxSize(),

        factory = { context ->

            TextureView(context).apply {

                isOpaque = false
            }
        },

        update = { texture ->

            manager.attach(
                controller,
                texture
            )

            manager.configure(

                fillScreen = state.fillScreen,

                mirror = state.mirror,

                grayscale = state.grayscale
            )
        },

        onRelease = {

            manager.detach()
        }
    )

    DisposableEffect(manager) {

        onDispose {

            manager.detach()
        }
    }
}
