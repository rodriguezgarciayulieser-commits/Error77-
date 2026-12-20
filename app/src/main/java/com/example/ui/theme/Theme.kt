package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorSurfaceLowLight = androidx.compose.ui.graphics.Color(0xFFF8FAFC)

private val ConstruyeLightColorScheme = lightColorScheme(
    primary = Navy800,
    onPrimary = PureWhite,
    primaryContainer = Navy100,
    onPrimaryContainer = Navy900,
    secondary = Orange600,
    onSecondary = PureWhite,
    secondaryContainer = Orange100,
    onSecondaryContainer = Orange700,
    tertiary = TealAccent,
    onTertiary = PureWhite,
    tertiaryContainer = TealContainer,
    onTertiaryContainer = Slate900,
    background = CanvasLight,
    onBackground = Slate900,
    surface = PureWhite,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate500,
    surfaceContainerLowest = PureWhite,
    surfaceContainerLow = ColorSurfaceLowLight,
    surfaceContainer = Slate100,
    surfaceContainerHigh = Slate200,
    outline = Slate300,
    outlineVariant = Slate200,
    error = ErrorRed,
    onError = PureWhite,
    errorContainer = ErrorRedContainer,
    onErrorContainer = ErrorRed
)

private val ConstruyeDarkColorScheme = darkColorScheme(
    primary = Orange400,
    onPrimary = Navy900,
    primaryContainer = Navy700,
    onPrimaryContainer = PureWhite,
    secondary = Orange500,
    onSecondary = PureWhite,
    secondaryContainer = Orange700,
    onSecondaryContainer = Orange100,
    tertiary = SuccessGreenDark,
    onTertiary = Navy900,
    tertiaryContainer = Navy600,
    onTertiaryContainer = DarkTextPrimary,
    background = DarkCanvas,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceHigh,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = DarkCanvas,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceHigh,
    surfaceContainerHigh = Navy600,
    outline = DarkOutline,
    outlineVariant = Navy700,
    error = androidx.compose.ui.graphics.Color(0xFFF87171),
    onError = Navy900,
    errorContainer = androidx.compose.ui.graphics.Color(0xFF7F1D1D),
    onErrorContainer = androidx.compose.ui.graphics.Color(0xFFFEE2E2)
)

val ConstruyeShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun ConstruyeIATheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ConstruyeDarkColorScheme else ConstruyeLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ConstruyeTypography,
        shapes = ConstruyeShapes,
        content = content
    )
}
