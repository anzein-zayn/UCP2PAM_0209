package com.ucp2.ternakku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.ucp2.ternakku.R

@Composable
fun TernakKUTheme(content: @Composable () -> Unit) {
    val colorScheme = lightColorScheme(
        primary = colorResource(R.color.green_primary),
        onPrimary = colorResource(R.color.white),
        secondary = colorResource(R.color.amber_accent),
        onSecondary = colorResource(R.color.black),
        background = colorResource(R.color.surface_light),
        onBackground = colorResource(R.color.on_background),
        surface = colorResource(R.color.white),
        onSurface = colorResource(R.color.on_surface),
        error = colorResource(R.color.error_red)
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
