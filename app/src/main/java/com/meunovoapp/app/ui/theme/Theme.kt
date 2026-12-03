package com.meunovoapp.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val NeonColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = NeonBackground,
    secondary = NeonGreen,
    onSecondary = NeonBackground,
    tertiary = NeonPink,
    background = NeonBackground,
    surface = NeonSurface,
    onBackground = NeonTextPrimary,
    onSurface = NeonTextPrimary,
    surfaceVariant = NeonSurfaceCard,
    onSurfaceVariant = NeonTextSecondary,
    outline = NeonBorder
)

@Composable
fun MeuNovoAppTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = NeonBackground.toArgb()
            window.navigationBarColor = NeonBackground.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = NeonColorScheme,
        typography = com.meunovoapp.app.ui.theme.Typography,
        content = content
    )
}
