package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val AetherDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = Obsidian,
    primaryContainer = NeonBlue,
    onPrimaryContainer = SlateText,
    secondary = CyanGlow,
    onSecondary = Obsidian,
    background = Obsidian,
    onBackground = SlateText,
    surface = ObsidianCard,
    onSurface = SlateText,
    surfaceVariant = DarkSurface,
    onSurfaceVariant = SlateMuted,
    outline = BorderCyan
)

@Composable
fun AetherOSTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = AetherDarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Obsidian.toArgb()
            window.navigationBarColor = Obsidian.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
