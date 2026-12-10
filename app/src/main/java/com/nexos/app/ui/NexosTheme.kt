package com.nexos.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NexosColors = darkColorScheme(
    primary = Color(0xFF00D8FF),
    onPrimary = Color(0xFF031024),
    secondary = Color(0xFF087CFF),
    tertiary = Color(0xFF725BFF),
    background = Color(0xFF061329),
    surface = Color(0xFF0B1F3D),
    onSurface = Color(0xFFF0F7FF),
    onBackground = Color(0xFFF0F7FF)
)

@Composable
fun NexosTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NexosColors,
        content = content
    )
}
