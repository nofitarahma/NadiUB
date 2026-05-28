package com.nadiub.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val NadiColorScheme = lightColorScheme(
    primary = OrangeAccent,
    onPrimary = White,
    secondary = SteelBlue,
    onSecondary = White,
    tertiary = WarmGray,
    background = White,
    onBackground = DarkGray,
    surface = White,
    onSurface = DarkGray,
    surfaceVariant = WarmGray,
    onSurfaceVariant = DarkGray,
    outline = SteelBlue
)

@Composable
fun NadiUBTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NadiColorScheme,
        content = content
    )
}