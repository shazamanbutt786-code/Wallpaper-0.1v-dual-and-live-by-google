package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val LuminaDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = ObsidianCanvas,
    primaryContainer = DeepCyanContainer,
    onPrimaryContainer = Alabaster,
    secondary = LuminousViolet,
    onSecondary = ObsidianCanvas,
    secondaryContainer = DeepVioletContainer,
    onSecondaryContainer = Alabaster,
    tertiary = AmberGold,
    onTertiary = ObsidianCanvas,
    tertiaryContainer = DeepAmberContainer,
    onTertiaryContainer = AmberGold,
    background = ObsidianCanvas,
    onBackground = Alabaster,
    surface = CharcoalElevated,
    onSurface = Alabaster,
    surfaceVariant = GlassSurface,
    onSurfaceVariant = SlateMuted,
    surfaceContainerLowest = ObsidianCanvas,
    surfaceContainerLow = CharcoalElevated,
    surfaceContainer = GlassSurface,
    surfaceContainerHigh = SurfaceHigher,
    outline = HairlineOutline,
    outlineVariant = HairlineOutline,
    error = CoralError,
    onError = Color.Black
)

private val LuminaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun LuminaWallsTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = LuminaDarkColorScheme,
        typography = LuminaTypography,
        shapes = LuminaShapes,
        content = content
    )
}
