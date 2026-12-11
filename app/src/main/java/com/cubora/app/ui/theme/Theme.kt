package com.cubora.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CuboraDarkColorScheme = darkColorScheme(
    primary = CuboraAccent,
    onPrimary = CuboraBackground,
    secondary = CuboraElevated,
    onSecondary = CuboraPrimaryText,
    background = CuboraBackground,
    onBackground = CuboraPrimaryText,
    surface = CuboraCard,
    onSurface = CuboraPrimaryText,
    surfaceVariant = CuboraSecondaryBackground,
    onSurfaceVariant = CuboraSecondaryText,
    outline = CuboraDivider
)

@Composable
fun CuboraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CuboraDarkColorScheme,
        typography = CuboraTypography,
        shapes = CuboraShapes,
        content = content
    )
}
