package com.juanperez.holocron.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val HolocronDarkColors = darkColorScheme(
    primary = Color(0xFFFFE81F),          // Amarillo clásico Star Wars
    onPrimary = Color(0xFF1A1A1A),
    background = Color(0xFF0D0F14),
    surface = Color(0xFF161922),
    surfaceVariant = Color(0xFF222736),
    onBackground = Color(0xFFF2F2F2),
    onSurface = Color(0xFFF2F2F2),
    onSurfaceVariant = Color(0xFFB8C0D4)
)

@Composable
fun HolocronTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HolocronDarkColors,
        content = content
    )
}