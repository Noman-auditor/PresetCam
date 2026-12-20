package com.example.presetcam.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.presetcam.navigation.PreviewMode
import com.example.presetcam.viewmodel.CameraViewModel
import com.example.presetcam.viewmodel.PlaybackViewModel

@Composable
fun StudioScreen(

    playback: PlaybackViewModel,

    camera: CameraViewModel,

    selectVideo: () -> Unit,

    openLiveCamera: () -> Unit
) {

    val video by playback.state
        .collectAsStateWithLifecycle()

    val source by camera.state
        .collectAsStateWithLifecycle()

    val controller by playback.controller.collectAsState()

    val live =
        source.mode == PreviewMode.LIVE_CAMERA

    var settings by rememberSaveable {

        mutableStateOf(false)
    }

    var controls by rememberSaveable {

        mutableStateOf(true)
    }

    val snackbar = remember {

        SnackbarHostState()
    }

    val modeColor by animateColorAsState(

        targetValue = if (live) LiveRed else Aqua,

        animationSpec = tween(220),

        label = "Mode color"
    )

    LaunchedEffect(source.error, video.error) {

        val message = source.error ?: video.error

        if (message != null) {

            snackbar.showSnackbar(message)

            if (source.error == message) {

                camera.error(null)

            } else {

                playback.error(null)
            }
        }
    }

    BackHandler(enabled = live) {

        camera.video()
    }

    Box(

        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {

        val activeController = controller

        when {

            live -> {

                CameraPreview(
                    camera,
                    source
                )
            }

            activeController != null &&
                    video.hasVideo -> {

                VideoOutput(
                    activeController,
                    source
                )
            }

            !video.connected -> {

                CircularProgressIndicator(

                    modifier = Modifier.align(
                        Alignment.Center
                    )
                )
            }

            else -> {

                EmptySource(selectVideo)
            }
        }

        if (video.buffering && !live) {

            CircularProgressIndicator(

                modifier = Modifier.align(
                    Alignment.Center
                )
            )
        }

        Box(

            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.92f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(

            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(12.dp)
        ) {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment = Alignment.CenterVertically
            ) {

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(

                        "PresetCam",

                        color = Color.White,

                        fontSize = 21.sp,

                        fontWeight = FontWeight.Bold
                    )

                    Text(

                        if (live) {

                            "● LIVE CAMERA"

                        } else {

                            "● VIDEO CAMERA"
                        },

                        color = modeColor,

                        fontSize = 11.sp,

                        fontWeight = FontWeight.Bold
                    )
                }

                IconButton(

                    onClick = selectVideo
                ) {

                    Icon(
                        Icons.Default.VideoLibrary,
                        "Select video"
                    )
                }

                IconButton(

                    onClick = {
                        controls = !controls
                    }
                ) {

                    Icon(

                        if (controls) {

                            Icons.Default.VisibilityOff

                        } else {

                            Icons.Default.Visibility
                        },

                        "Toggle controls"
                    )
                }

                IconButton(

                    onClick = {
                        settings = true
                    }
                ) {

                    Icon(
                        Icons.Default.Settings,
                        "Settings"
                    )
                }
            }

            if (live) {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(
                            10.dp,
                            Alignment.End
                        )
                ) {

                    StudioIcon(

                        Icons.Default.Cameraswitch,

                        "Switch camera",

                        action = camera::flip
                    )

                    StudioIcon(

                        if (source.torch) {

                            Icons.Default.FlashOn

                        } else {

                            Icons.Default.FlashOff
                        },

                        "Flashlight",

                        enabled = source.flashAvailable,

                        active = source.torch,

                        action = camera::toggleTorch
                    )
                }
            }
        }

        BoxWithConstraints(

            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(12.dp)
        ) {

            val compact = maxHeight < 540.dp

            Column(

                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 620.dp)
                    .fillMaxWidth()
                    .then(

                        if (compact) {

                            Modifier
                                .heightIn(
                                    max = maxHeight * 0.67f
                                )
                                .verticalScroll(
                                    rememberScrollState()
                                )

                        } else {

                            Modifier
                        }
                    ),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                if (live && video.hasVideo && controls) {

                    Surface(

                        color = Color.Black.copy(
                            alpha = 0.75f
                        ),

                        shape = RoundedCornerShape(16.dp)
                    ) {

                        Text(

                            text = if (video.playing) {

                                "● Preset playing in background"

                            } else {

                                "Preset playback inactive"
                            },

                            modifier = Modifier.padding(
                                horizontal = 14.dp,
                                vertical = 9.dp
                            ),

                            color = Aqua,

                            fontSize = 12.sp
                        )
                    }
                }

                if (controls && video.hasVideo) {

                    StudioControls(
                        video,
                        playback,
                        selectVideo
                    )
                }

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    Button(

                        onClick = camera::video,

                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp),

                        colors = ButtonDefaults.buttonColors(

                            containerColor = if (!live) {

                                Aqua

                            } else {

                                Panel
                            },

                            contentColor = if (!live) {

                                Color.Black

                            } else {

                                Color.White
                            }
                        ),

                        shape = RoundedCornerShape(18.dp)
                    ) {

                        Text(

                            "VIDEO CAMERA",

                            fontWeight = FontWeight.Bold,

                            fontSize = 12.sp
                        )
                    }

                    Button(

                        onClick = openLiveCamera,

                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp),

                        colors = ButtonDefaults.buttonColors(

                            containerColor = if (live) {

                                LiveRed

                            } else {

                                Panel
                            },

                            contentColor = Color.White
                        ),

                        shape = RoundedCornerShape(18.dp)
                    ) {

                        Text(

                            "LIVE CAMERA",

                            fontWeight = FontWeight.Bold,

                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        SnackbarHost(

            hostState = snackbar,

            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(
                    top = 115.dp,
                    start = 12.dp,
                    end = 12.dp
                )
        )
    }

    if (settings) {

        AlertDialog(

            onDismissRequest = {
                settings = false
            },

            title = {
                Text("Studio Settings")
            },

            text = {

                Column(

                    modifier = Modifier.verticalScroll(
                        rememberScrollState()
                    )
                ) {

                    SettingRow(

                        "Mirror preset video",

                        source.mirror,

                        camera::toggleMirror
                    )

                    SettingRow(

                        "Grayscale preset",

                        source.grayscale,

                        camera::toggleGrayscale
                    )

                    SettingRow(

                        "Fill preview",

                        source.fillScreen,

                        camera::toggleFill
                    )

                    HorizontalDivider()

                    SettingRow(

                        "Continuous loop",

                        video.loop,

                        playback::toggleLoop
                    )

                    SettingRow(

                        "Mute preset",

                        video.muted,

                        playback::toggleMute
                    )

                    HorizontalDivider()

                    Spacer(Modifier.height(12.dp))

                    Text(

                        "Background playback",

                        fontWeight = FontWeight.Bold
                    )

                    Text(

                        "Active playback continues when " +
                        "switching camera sources or leaving " +
                        "the app.",

                        color = SecondaryText,

                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(10.dp))

                    TextButton(

                        onClick = {

                            settings = false

                            selectVideo()
                        }
                    ) {

                        Text("Select another video")
                    }

                    TextButton(

                        onClick = {

                            playback.stopPlayback()

                            settings = false
                        }
                    ) {

                        Text(
                            "Stop playback",
                            color = LiveRed
                        )
                    }

                    Text(

                        "PresetCam Studio 2.0",

                        fontSize = 12.sp,

                        color = SecondaryText
                    )
                }
            },

            confirmButton = {

                TextButton(

                    onClick = {
                        settings = false
                    }
                ) {

                    Text("Done")
                }
            }
        )
    }
}

@Composable
private fun SettingRow(

    title: String,

    checked: Boolean,

    action: () -> Unit
) {

    Row(

        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),

        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(

            title,

            modifier = Modifier.weight(1f)
        )

        Switch(

            checked = checked,

            onCheckedChange = {
                action()
            }
        )
    }
}

@Composable
private fun EmptySource(

    selectVideo: () -> Unit
) {

    Box(

        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF131B21),
                        Color.Black
                    )
                )
            ),

        contentAlignment = Alignment.Center
    ) {

        Column(

            modifier = Modifier
                .padding(24.dp)
                .verticalScroll(
                    rememberScrollState()
                ),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Icon(

                Icons.Default.VideoLibrary,

                contentDescription = null,

                tint = Aqua,

                modifier = Modifier.size(76.dp)
            )

            Spacer(Modifier.height(18.dp))

            Text(

                "Choose a video source",

                fontSize = 23.sp,

                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(10.dp))

            Text(

                "Your preset will be saved automatically.",

                color = SecondaryText,

                fontSize = 13.sp
            )

            Spacer(Modifier.height(24.dp))

            Button(

                onClick = selectVideo,

                modifier = Modifier.height(52.dp),

                shape = RoundedCornerShape(16.dp)
            ) {

                Icon(

                    Icons.Default.FolderOpen,

                    contentDescription = null
                )

                Spacer(Modifier.width(8.dp))

                Text("SELECT VIDEO")
            }
        }
    }
}
