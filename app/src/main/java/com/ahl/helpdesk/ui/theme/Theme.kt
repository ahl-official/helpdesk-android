package com.ahl.helpdesk.ui.theme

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
    primary = HelpDeskPrimary,
    onPrimary = Color.White,
    primaryContainer = HelpDeskPrimaryContainerLight,
    onPrimaryContainer = VoiceUpOnPrimaryContainerLight,
    background = VoiceUpBackgroundLight,
    onBackground = HelpDeskTextHeadingLight,
    surface = VoiceUpSurfaceLight,
    onSurface = HelpDeskTextHeadingLight,
    surfaceVariant = VoiceUpSurfaceVariantLight,
    onSurfaceVariant = HelpDeskTextBodyLight,
    outline = VoiceUpBorderLight
)

private val DarkColorScheme = darkColorScheme(
    primary = HelpDeskPrimary,
    onPrimary = Color.White,
    primaryContainer = HelpDeskPrimaryContainerDark,
    onPrimaryContainer = VoiceUpOnPrimaryContainerDark,
    background = VoiceUpBackgroundDark,
    onBackground = HelpDeskTextHeadingDark,
    surface = VoiceUpSurfaceDark,
    onSurface = HelpDeskTextHeadingDark,
    surfaceVariant = VoiceUpSurfaceVariantDark,
    onSurfaceVariant = HelpDeskTextBodyDark,
    outline = VoiceUpBorderDark
)

@Composable
fun HelpDeskTheme(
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
