package com.example.presetcam

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.example.presetcam.navigation.PreviewMode
import com.example.presetcam.permissions.AppPermissions
import com.example.presetcam.ui.AppTheme
import com.example.presetcam.ui.StudioScreen
import com.example.presetcam.viewmodel.CameraViewModel
import com.example.presetcam.viewmodel.PlaybackViewModel

class MainActivity : ComponentActivity() {

    private val playback: PlaybackViewModel by viewModels()

    private val camera: CameraViewModel by viewModels()

    private val videoPicker = registerForActivityResult(

        ActivityResultContracts.OpenDocument()

    ) { uri ->

        if (uri != null) {

            camera.video()

            playback.select(uri)
        }
    }

    private val cameraPermission =
        registerForActivityResult(

            ActivityResultContracts.RequestPermission()

        ) { granted ->

            if (granted) {

                camera.live()

            } else {

                camera.error(
                    "Camera permission denied. " +
                    "Enable Camera in Android app settings."
                )
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            AppTheme {

                StudioScreen(

                    playback = playback,

                    camera = camera,

                    selectVideo = {

                        videoPicker.launch(
                            arrayOf("video/*")
                        )
                    },

                    openLiveCamera = {

                        if (
                            AppPermissions.cameraGranted(
                                this
                            )
                        ) {

                            camera.live()

                        } else {

                            cameraPermission.launch(
                                AppPermissions.CAMERA
                            )
                        }
                    }
                )
            }
        }
    }

    override fun onStart() {

        super.onStart()

        playback.connect()
    }

    override fun onResume() {

        super.onResume()

        playback.connect()

        playback.refresh()

        if (
            camera.state.value.mode ==
            PreviewMode.LIVE_CAMERA &&
            !AppPermissions.cameraGranted(this)
        ) {

            camera.video()
        }
    }

    override fun onPause() {

        super.onPause()

        // Background media must not be paused here.
    }

    override fun onStop() {

        camera.torchOff()

        playback.disconnect()

        super.onStop()
    }

    override fun onDestroy() {

        // VideoPlaybackService owns the player.

        super.onDestroy()
    }
}
