package ru.kater1nart.playlistmaker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PlaylistBlue = Color(0xFF3772E7)
private val Ink = Color(0xFF1A1B22)
private val LightColors = lightColorScheme(primary = PlaylistBlue, background = Color.White,
    surface = Color.White, onBackground = Ink, onSurface = Ink, onSurfaceVariant = Color(0xFFAEAFB4))
private val DarkColors = darkColorScheme(primary = PlaylistBlue, background = Ink,
    surface = Ink, onBackground = Color.White, onSurface = Color.White, onSurfaceVariant = Color(0xFFAEAFB4))

@Composable fun PlaylistTheme(darkTheme: Boolean=false, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (darkTheme) DarkColors else LightColors, content = content)
}
