package com.example.voiceup.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = VoiceUpPrimary,
    onPrimary = Color.White,
    primaryContainer = VoiceUpPrimaryContainerLight,
    onPrimaryContainer = VoiceUpOnPrimaryContainerLight,
    background = VoiceUpBackgroundLight,
    onBackground = VoiceUpTextHeadingLight,
    surface = VoiceUpSurfaceLight,
    onSurface = VoiceUpTextHeadingLight,
    surfaceVariant = VoiceUpSurfaceVariantLight,
    onSurfaceVariant = VoiceUpTextBodyLight,
    outline = VoiceUpBorderLight
)

private val DarkColorScheme = darkColorScheme(
    primary = VoiceUpPrimary,
    onPrimary = Color.White,
    primaryContainer = VoiceUpPrimaryContainerDark,
    onPrimaryContainer = VoiceUpOnPrimaryContainerDark,
    background = VoiceUpBackgroundDark,
    onBackground = VoiceUpTextHeadingDark,
    surface = VoiceUpSurfaceDark,
    onSurface = VoiceUpTextHeadingDark,
    surfaceVariant = VoiceUpSurfaceVariantDark,
    onSurfaceVariant = VoiceUpTextBodyDark,
    outline = VoiceUpBorderDark
)

@Composable
fun VoiceUpTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            @Suppress("DEPRECATION")
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
