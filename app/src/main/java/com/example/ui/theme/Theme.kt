package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AscendDarkColorScheme = darkColorScheme(
    primary = AccentVolt,
    onPrimary = OnAccentVolt,
    primaryContainer = AccentVoltDim,
    onPrimaryContainer = AccentVolt,
    secondary = AccentViolet,
    onSecondary = TextPrimary,
    secondaryContainer = AccentVioletDim,
    onSecondaryContainer = AccentViolet,
    tertiary = AccentAmber,
    onTertiary = ObsidianBg,
    tertiaryContainer = AccentAmberDim,
    onTertiaryContainer = AccentAmber,
    error = AccentCoral,
    onError = TextPrimary,
    errorContainer = AccentCoralDim,
    onErrorContainer = AccentCoral,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SurfaceLow,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = SurfaceLowest,
    surfaceContainerLow = SurfaceLow,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceHigh,
    surfaceContainerHighest = OutlineSubtle,
    outline = OutlineSubtle,
    outlineVariant = OutlineStrong
)

// Crisp, slightly sharper holographic RPG panel corners
val AscendShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun AscendTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AscendDarkColorScheme,
        typography = AscendTypography,
        shapes = AscendShapes,
        content = content
    )
}
