package com.example.presetcam.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Aqua = Color(0xFF31E3BC)

val LiveRed = Color(0xFFFF505D)

val Panel = Color(0xFF14191F)

val Control = Color(0xFF252D35)

val SecondaryText = Color(0xFFACB6C1)

@Composable
fun AppTheme(
    content: @Composable () -> Unit
) {

    MaterialTheme(

        colorScheme = darkColorScheme(

            primary = Aqua,

            onPrimary = Color.Black,

            background = Color.Black,

            surface = Panel,

            onBackground = Color.White,

            onSurface = Color.White,

            error = LiveRed
        ),

        content = content
    )
}
