package com.arpit.wallpaperstudio.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF8AB4F8),
    onPrimary = Color(0xFF0B1020),
    secondary = Color(0xFFA78BFA),
    background = Color(0xFF0B1020),
    onBackground = Color(0xFFE5E7EB),
    surface = Color(0xFF121A2E),
    onSurface = Color(0xFFE5E7EB),
    surfaceVariant = Color(0xFF1C2740),
    onSurfaceVariant = Color(0xFFB6BFCF),
)

/** The app always uses this dark look, whatever the phone's own setting is. */
@Composable
fun WallpaperStudioTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkScheme, content = content)
}
