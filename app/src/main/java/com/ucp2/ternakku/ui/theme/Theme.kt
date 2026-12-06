package com.ucp2.ternakku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = Color.White,
    secondary = AmberAccent,
    background = SurfaceLight,
    surface = Color.White,
    error = ErrorRed,
    onSecondary = Color.Black,
    onBackground = Color(0xFF1A1C19),
    onSurface = Color(0xFF1A1C19)
)

@Composable
fun TernakKUTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
