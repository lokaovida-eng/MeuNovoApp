package com.meunovoapp.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val TacticalColorScheme = darkColorScheme(
    primary = TacticalGreen,
    onPrimary = TacticalBackground,
    secondary = TacticalCrimson,
    onSecondary = TacticalBackground,
    tertiary = TacticalAmber,
    background = TacticalBackground,
    surface = TacticalSurface,
    onBackground = NeonTextPrimary,
    onSurface = NeonTextPrimary,
    surfaceVariant = TacticalSurfaceCard,
    onSurfaceVariant = NeonTextSecondary,
    outline = TacticalBorder
)

@Composable
fun MeuNovoAppTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = TacticalBackground.toArgb()
            window.navigationBarColor = TacticalBackground.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = TacticalColorScheme,
        typography = Typography(),
        content = content
    )
}
