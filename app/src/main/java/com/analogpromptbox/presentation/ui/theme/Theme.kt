package com.analogpromptbox.presentation.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Analog hardware colors
val MetalGray = Color(0xFF8A8A8A)
val DarkMetal = Color(0xFF4A4A4A)
val KeycapBlack = Color(0xFF2A2A2A)
val KeycapDarkGray = Color(0xFF3A3A3A)
val DisplayGreen = Color(0xFF00FF66)
val DisplayDarkGreen = Color(0xFF003311)
val YoloRed = Color(0xFFFF3333)
val YoloDarkRed = Color(0xFF661111)
val LedGreen = Color(0xFF33FF33)
val LedOff = Color(0xFF333333)

private val DarkColorScheme = darkColorScheme(
    primary = DisplayGreen,
    secondary = MetalGray,
    tertiary = YoloRed,
    background = DarkMetal,
    surface = KeycapBlack,
    onPrimary = Color.Black,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = DisplayGreen,
    onSurface = Color.White
)

@Composable
fun AnalogPromptBoxTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}
