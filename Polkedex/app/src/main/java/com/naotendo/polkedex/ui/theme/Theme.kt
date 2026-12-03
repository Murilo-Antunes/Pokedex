package com.naotendo.polkedex.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = PokedexRed,
    onPrimary = Color.White,
    background = ScreenBackground,
    onBackground = InkDark,
    surface = Color.White,
    onSurface = InkDark,
)

@Composable
fun PolkedexTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LightColors, content = content)
}
