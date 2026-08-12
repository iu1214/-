package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView

private val DarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = CyberBackground,
    primaryContainer = CyanDark,
    onPrimaryContainer = TextPrimary,
    secondary = NeonEmerald,
    onSecondary = CyberBackground,
    secondaryContainer = EmeraldDark,
    onSecondaryContainer = TextPrimary,
    tertiary = HoneypotPurple,
    onTertiary = TextPrimary,
    tertiaryContainer = HoneypotPurpleDark,
    background = CyberBackground,
    onBackground = TextPrimary,
    surface = CyberSurface,
    onSurface = TextPrimary,
    surfaceVariant = CyberSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = CyberSurfaceBorder,
    error = StatusErrorCoral,
    onError = TextPrimary
)

private val LightColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = CyberBackground,
    primaryContainer = CyanDark,
    onPrimaryContainer = TextPrimary,
    secondary = NeonEmerald,
    onSecondary = CyberBackground,
    secondaryContainer = EmeraldDark,
    onSecondaryContainer = TextPrimary,
    tertiary = HoneypotPurple,
    onTertiary = TextPrimary,
    tertiaryContainer = HoneypotPurpleDark,
    background = CyberBackground,
    onBackground = TextPrimary,
    surface = CyberSurface,
    onSurface = TextPrimary,
    surfaceVariant = CyberSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = CyberSurfaceBorder,
    error = StatusErrorCoral,
    onError = TextPrimary
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
