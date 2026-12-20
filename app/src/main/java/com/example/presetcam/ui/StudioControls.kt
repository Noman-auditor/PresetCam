package com.example.presetcam.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presetcam.viewmodel.PlaybackState
import com.example.presetcam.viewmodel.PlaybackViewModel
import java.util.Locale

@Composable
fun StudioControls(

    state: PlaybackState,

    playback: PlaybackViewModel,

    selectVideo: () -> Unit
) {

    var drag by remember(state.duration) {

        mutableStateOf<Float?>(null)
    }

    var menu by remember {

        mutableStateOf(false)
    }

    val enabled = state.connected && state.hasVideo

    val max = state.duration
        .coerceAtLeast(1L)
        .toFloat()

    Column(

        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color.Black.copy(alpha = 0.82f),
                RoundedCornerShape(24.dp)
            )
            .padding(14.dp)
    ) {

        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement = Arrangement.SpaceBetween,

            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                formatTime(
                    drag?.toLong() ?: state.position
                ),
                fontSize = 12.sp
            )

            Text(

                text = when {

                    !state.connected -> "CONNECTING"

                    state.buffering -> "BUFFERING"

                    state.playing -> "PLAYING"

                    else -> "PAUSED"
                },

                color = Aqua,

                fontWeight = FontWeight.Bold,

                fontSize = 11.sp
            )

            Text(

                formatTime(state.duration),

                fontSize = 12.sp,

                color = SecondaryText
            )
        }

        Slider(

            value = (
                drag ?: state.position.toFloat()
                ).coerceIn(0f, max),

            onValueChange = {

                drag = it
            },

            onValueChangeFinished = {

                drag?.let {

                    playback.seek(it.toLong())
                }

                drag = null
            },

            valueRange = 0f..max,

            enabled = enabled &&
                    state.seekable &&
                    state.duration > 0L
        )

        Row(

            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement = Arrangement.SpaceEvenly,

            verticalAlignment = Alignment.CenterVertically
        ) {

            StudioIcon(

                Icons.Default.SkipPrevious,

                "Previous video",

                enabled && state.hasPrevious,

                action = playback::previous
            )

            StudioIcon(

                Icons.Default.Replay,

                "Restart",

                enabled,

                action = playback::restart
            )

            FilledIconButton(

                onClick = playback::playPause,

                enabled = enabled,

                modifier = Modifier.size(60.dp)
            ) {

                Icon(

                    if (state.playRequested) {

                        Icons.Default.Pause

                    } else {

                        Icons.Default.PlayArrow
                    },

                    contentDescription = "Play or pause",

                    modifier = Modifier.size(32.dp)
                )
            }

            StudioIcon(

                Icons.Default.RepeatOne,

                "Loop",

                enabled,

                state.loop,

                playback::toggleLoop
            )

            StudioIcon(

                if (state.muted) {

                    Icons.Default.VolumeOff

                } else {

                    Icons.Default.VolumeUp
                },

                "Mute",

                enabled,

                state.muted,

                playback::toggleMute
            )
        }

        Spacer(Modifier.height(8.dp))

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(
                    rememberScrollState()
                ),

            horizontalArrangement = Arrangement.spacedBy(
                12.dp,
                Alignment.CenterHorizontally
            ),

            verticalAlignment = Alignment.CenterVertically
        ) {

            OutlinedButton(

                onClick = selectVideo
            ) {

                Icon(
                    Icons.Default.VideoLibrary,
                    contentDescription = null
                )

                Spacer(Modifier.width(8.dp))

                Text("Select Video")
            }

            Box {

                OutlinedButton(

                    onClick = {
                        menu = true
                    },

                    enabled = enabled
                ) {

                    Icon(

                        Icons.Default.Speed,

                        contentDescription = null
                    )

                    Spacer(Modifier.width(6.dp))

                    Text("${state.speed}x")
                }

                DropdownMenu(

                    expanded = menu,

                    onDismissRequest = {
                        menu = false
                    }
                ) {

                    listOf(
                        0.5f,
                        1f,
                        1.5f,
                        2f
                    ).forEach { speed ->

                        DropdownMenuItem(

                            text = {
                                Text("${speed}x")
                            },

                            onClick = {

                                playback.speed(speed)

                                menu = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StudioIcon(

    icon: ImageVector,

    description: String,

    enabled: Boolean = true,

    active: Boolean = false,

    action: () -> Unit
) {

    IconButton(

        onClick = action,

        enabled = enabled,

        modifier = Modifier
            .size(46.dp)
            .background(

                if (active) {

                    Aqua.copy(alpha = 0.18f)

                } else {

                    Control
                },

                CircleShape
            )
    ) {

        Icon(

            imageVector = icon,

            contentDescription = description,

            tint = when {

                !enabled -> Color.Gray

                active -> Aqua

                else -> Color.White
            }
        )
    }
}

private fun formatTime(ms: Long): String {

    val seconds = ms.coerceAtLeast(0L) / 1000L

    val h = seconds / 3600

    val m = seconds / 60 % 60

    val s = seconds % 60

    return if (h > 0) {

        String.format(
            Locale.US,
            "%02d:%02d:%02d",
            h, m, s
        )

    } else {

        String.format(
            Locale.US,
            "%02d:%02d",
            m, s
        )
    }
}
