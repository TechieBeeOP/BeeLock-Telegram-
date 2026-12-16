package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class BeeLockVisualConfig(
    val palette: BeeLockPalette = BeeLockPalette.ORANGE_WHITE,
    val surfaceStyle: SurfaceStyle = SurfaceStyle.LIQUID_GLASS,
    val isDark: Boolean = false
)

val LocalBeeLockVisualConfig = staticCompositionLocalOf { BeeLockVisualConfig() }

val BeeLockShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BeeLockTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    palette: BeeLockPalette = BeeLockPalette.ORANGE_WHITE,
    surfaceStyle: SurfaceStyle = SurfaceStyle.LIQUID_GLASS,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = colorSchemeFor(palette = palette, darkTheme = darkTheme)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    val visualConfig = BeeLockVisualConfig(
        palette = palette,
        surfaceStyle = surfaceStyle,
        isDark = darkTheme
    )

    CompositionLocalProvider(LocalBeeLockVisualConfig provides visualConfig) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BeeLockTypography,
            shapes = BeeLockShapes,
            content = content
        )
    }
}
