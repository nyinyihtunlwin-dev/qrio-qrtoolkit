package com.nyinyihtunlwin.qrtoolkit.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val QrioDark = darkColorScheme(
    primary = Color(0xFF6AE4C7),
    secondary = Color(0xFF6AE4C7),
    tertiary = Color(0xFF6AE4C7),

    background = Color(0xFF0B0F14),
    surface = Color(0xFF121824),
    surfaceVariant = Color(0xFF161F2E),

    onPrimary = Color(0xFF07110F),
    onSecondary = Color(0xFF07110F),
    onTertiary = Color(0xFF07110F),

    onBackground = Color(0xFFEAF0FF),
    onSurface = Color(0xFFEAF0FF),
    onSurfaceVariant = Color(0xFFA9B4CC),

    outline = Color(0xFF263246)
)

@Composable
fun QrioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = QrioDark,
        content = content
    )
}