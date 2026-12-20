package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FunPayDarkColors = darkColorScheme(
    primary = ElectricPurple,
    onPrimary = PureWhite,
    primaryContainer = DeepPurple,
    onPrimaryContainer = PureWhite,
    secondary = NeonViolet,
    onSecondary = AlmostBlack,
    secondaryContainer = SurfaceDarkElevated,
    onSecondaryContainer = PureWhite,
    tertiary = CrownGold,
    onTertiary = AlmostBlack,
    background = AlmostBlack,
    onBackground = PureWhite,
    surface = SurfaceDarkBase,
    onSurface = PureWhite,
    surfaceVariant = SurfaceDarkCard,
    onSurfaceVariant = TextSecondaryDark,
    outline = SurfaceDarkOutline,
    outlineVariant = SurfaceDarkElevated,
    error = DebitRose,
    onError = AlmostBlack,
    errorContainer = DebitRoseBg,
    onErrorContainer = DebitRose
)

private val FunPayLightColors = lightColorScheme(
    primary = ElectricPurple,
    onPrimary = PureWhite,
    primaryContainer = LightSurfaceVariant,
    onPrimaryContainer = DeepPurple,
    secondary = DeepPurple,
    onSecondary = PureWhite,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = LightOnSurface,
    tertiary = CrownGold,
    onTertiary = AlmostBlack,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSecondary,
    outline = LightOutline,
    outlineVariant = LightSurfaceVariant,
    error = DebitRose,
    onError = PureWhite,
    errorContainer = DebitRoseBg,
    onErrorContainer = PureWhite
)

private val FunPayShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun FunPayTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) FunPayDarkColors else FunPayLightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = FunPayShapes,
        content = content
    )
}
