package com.example.bilibilistimulation.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = BiliPink,
    onPrimary = Color.White,
    secondary = BiliBlue,
    background = BiliBackground,
    onBackground = BiliTextPrimary,
    surface = Color.White,
    onSurface = BiliTextPrimary,
    surfaceVariant = BiliBackground,
    onSurfaceVariant = BiliTextSecondary,
    outline = BiliDivider
)

private val DarkColors = darkColorScheme(
    primary = BiliPink,
    onPrimary = Color.White,
    secondary = BiliBlue,
    background = BiliBackgroundDark,
    onBackground = BiliTextPrimaryDark,
    surface = BiliSurfaceDark,
    onSurface = BiliTextPrimaryDark,
    surfaceVariant = BiliSurfaceDark,
    onSurfaceVariant = BiliTextSecondary,
    outline = BiliDividerDark
)

@Composable
fun BilibiliStimulationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
