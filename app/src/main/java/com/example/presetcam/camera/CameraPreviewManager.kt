package com.example.presetcam.camera

import android.content.Context
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.guava.await

class CameraPreviewManager(
    context: Context
) {

    private val app = context.applicationContext

    private var provider: ProcessCameraProvider? = null

    private var preview: Preview? = null

    private var camera: Camera? = null

    suspend fun bind(
        owner: LifecycleOwner,
        previewView: PreviewView,
        front: Boolean
    ): Boolean {

        val availableProvider =
            ProcessCameraProvider
                .getInstance(app)
                .await()

        release()

        provider = availableProvider

        val selector = if (front) {

            CameraSelector.DEFAULT_FRONT_CAMERA

        } else {

            CameraSelector.DEFAULT_BACK_CAMERA
        }

        check(availableProvider.hasCamera(selector)) {

            if (front) {
                "Front camera is unavailable."
            } else {
                "Rear camera is unavailable."
            }
        }

        val cameraPreview = Preview.Builder()
            .build()

        cameraPreview.setSurfaceProvider(
            previewView.surfaceProvider
        )

        preview = cameraPreview

        val boundCamera =
            availableProvider.bindToLifecycle(
                owner,
                selector,
                cameraPreview
            )

        camera = boundCamera

        return boundCamera.cameraInfo.hasFlashUnit()
    }

    suspend fun setTorch(enabled: Boolean) {

        val activeCamera = camera
            ?: error("Camera is not connected.")

        check(activeCamera.cameraInfo.hasFlashUnit()) {
            "This camera has no flashlight."
        }

        activeCamera.cameraControl
            .enableTorch(enabled)
            .await()
    }

    fun release() {

        camera?.let { current ->

            if (current.cameraInfo.hasFlashUnit()) {

                runCatching {
                    current.cameraControl.enableTorch(false)
                }
            }
        }

        preview?.let { activePreview ->

            provider?.unbind(activePreview)

            activePreview.setSurfaceProvider(null)
        }

        preview = null

        camera = null

        provider = null
    }
}
