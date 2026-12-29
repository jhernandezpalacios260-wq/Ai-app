package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LunaDarkColorScheme = darkColorScheme(
    primary = AccentIndigo,
    onPrimary = Color.White,
    primaryContainer = AccentIndigoDim,
    onPrimaryContainer = AccentIndigoLight,
    secondary = AccentViolet,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2E1A5E),
    onSecondaryContainer = AccentVioletLight,
    tertiary = AccentCyan,
    onTertiary = LunaDarkBg,
    tertiaryContainer = Color(0xFF0A3340),
    onTertiaryContainer = AccentCyanLight,
    background = LunaDarkBg,
    onBackground = TextPrimary,
    surface = LunaCardBg,
    onSurface = TextPrimary,
    surfaceVariant = LunaCardElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = LunaInputBg,
    surfaceContainerLow = LunaSurface,
    surfaceContainer = LunaCardBg,
    surfaceContainerHigh = LunaCardElevated,
    surfaceContainerHighest = Color(0xFF242C3D),
    outline = LunaBorder,
    outlineVariant = LunaBorderSubtle,
    error = AccentRose,
    onError = Color.White,
    errorContainer = Color(0xFF3F151A),
    onErrorContainer = Color(0xFFFCA5A5)
)

val LunaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun LunaAIStudioTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LunaDarkColorScheme,
        typography = AppTypography,
        shapes = LunaShapes,
        content = content
    )
}
