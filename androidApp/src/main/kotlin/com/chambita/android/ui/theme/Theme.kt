package com.chambita.android.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Colores de Chambita — verde trabajo
private val Verde = Color(0xFF2E7D32)
private val VerdeClaro = Color(0xFF60AD5E)
private val Naranja = Color(0xFFFF6F00)

private val LightColors = lightColorScheme(
    primary = Verde,
    onPrimary = Color.White,
    secondary = Naranja,
    onSecondary = Color.White,
    background = Color(0xFFF5F5F5),
    surface = Color.White
)

private val DarkColors = darkColorScheme(
    primary = VerdeClaro,
    onPrimary = Color.Black,
    secondary = Naranja,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E)
)

@Composable
fun ChambitaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
