package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = MsomajiBlue,
    onPrimary = Color.White,
    primaryContainer = MsomajiBlueContainer,
    onPrimaryContainer = MsomajiOnBlueContainer,
    secondary = MsomajiGreen,
    onSecondary = Color.White,
    secondaryContainer = MsomajiGreenContainer,
    onSecondaryContainer = MsomajiOnGreenContainer,
    tertiary = MsomajiTeal,
    onTertiary = Color.White,
    tertiaryContainer = MsomajiTealContainer,
    onTertiaryContainer = MsomajiOnTealContainer,
    background = MsomajiBackground,
    onBackground = MsomajiInk,
    surface = MsomajiSurface,
    onSurface = MsomajiInk,
    surfaceVariant = MsomajiSurfaceVariant,
    onSurfaceVariant = MsomajiMuted,
    outline = MsomajiOutline,
    outlineVariant = Color(0xFFDCE5F2),
    error = MsomajiError,
    onError = Color.White,
    errorContainer = MsomajiErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = MsomajiBlueLight,
    onPrimary = Color(0xFF04265E),
    primaryContainer = MsomajiBlueContainerDark,
    onPrimaryContainer = Color(0xFFDCE8FF),
    secondary = MsomajiGreenLight,
    onSecondary = Color(0xFF03381F),
    secondaryContainer = MsomajiGreenContainerDark,
    onSecondaryContainer = Color(0xFFD3F5E3),
    tertiary = MsomajiTealLight,
    onTertiary = Color(0xFF02343A),
    background = MsomajiBackgroundDark,
    onBackground = MsomajiInkDark,
    surface = MsomajiSurfaceDark,
    onSurface = MsomajiInkDark,
    surfaceVariant = MsomajiSurfaceVariantDark,
    onSurfaceVariant = MsomajiMutedDark,
    outline = MsomajiOutlineDark,
    outlineVariant = Color(0xFF253552)
)

val MsomajiShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MsomajiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MsomajiTypography,
        shapes = MsomajiShapes,
        content = content
    )
}
