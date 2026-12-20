package com.example.presetcam.ui

import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.presetcam.camera.CameraPreviewManager
import com.example.presetcam.viewmodel.CameraState
import com.example.presetcam.viewmodel.CameraViewModel
import kotlinx.coroutines.CancellationException

@Composable
fun CameraPreview(

    camera: CameraViewModel,

    state: CameraState
) {

    val context = LocalContext.current

    val owner = LocalLifecycleOwner.current

    val manager = remember(context) {

        CameraPreviewManager(context)
    }

    val preview = remember(context) {

        PreviewView(context).apply {

            implementationMode =
                PreviewView.ImplementationMode.COMPATIBLE

            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    var bound by remember {

        mutableStateOf(false)
    }

    AndroidView(

        factory = { preview },

        modifier = Modifier.fillMaxSize()
    )

    LaunchedEffect(owner, state.front) {

        bound = false

        camera.flashAvailable(false)

        try {

            val flash = manager.bind(

                owner = owner,

                previewView = preview,

                front = state.front
            )

            camera.flashAvailable(flash)

            bound = true

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            camera.video()

            camera.error(
                e.message ?: "Camera unavailable."
            )
        }
    }

    LaunchedEffect(

        bound,

        state.torch,

        state.flashAvailable
    ) {

        if (bound && state.flashAvailable) {

            try {

                manager.setTorch(state.torch)

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                camera.torchOff()

                camera.error(
                    "Cannot change flashlight."
                )
            }
        }
    }

    DisposableEffect(manager) {

        onDispose {

            manager.release()
        }
    }
}
