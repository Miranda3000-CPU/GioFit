package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = TerracottaPrimaryDark,
    onPrimary = OnTerracottaDark,
    primaryContainer = TerracottaContainerDark,
    onPrimaryContainer = OnTerracottaContainerDark,
    secondary = SageSecondaryDark,
    onSecondary = OnSageDark,
    secondaryContainer = SageContainerDark,
    onSecondaryContainer = OnSageContainerDark,
    tertiary = ClayTertiaryDark,
    onTertiary = OnClayDark,
    tertiaryContainer = ClayContainerDark,
    onTertiaryContainer = OnClayContainerDark,
    background = WarmEspressoBackground,
    onBackground = CreamOnBackgroundDark,
    surface = WarmEspressoBackground,
    onSurface = CreamOnBackgroundDark,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = WarmSandOnVariantDark,
    surfaceContainerLowest = WarmEspressoBackground,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    outline = OutlineDark,
    outlineVariant = DarkSurfaceVariant,
    error = SoftError,
    onError = OnSoftError
)

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = OnTerracotta,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = OnTerracottaContainer,
    secondary = SageSecondary,
    onSecondary = OnSage,
    secondaryContainer = SageContainer,
    onSecondaryContainer = OnSageContainer,
    tertiary = ClayTertiary,
    onTertiary = OnClay,
    tertiaryContainer = ClayContainer,
    onTertiaryContainer = OnClayContainer,
    background = WarmCreamBackground,
    onBackground = EspressoOnBackground,
    surface = LinenSurface,
    onSurface = EspressoOnBackground,
    surfaceVariant = LinenSurfaceVariant,
    onSurfaceVariant = WarmTaupeOnSurfaceVariant,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    outline = SoftOutline,
    outlineVariant = SoftOutlineVariant,
    error = SoftError,
    onError = OnSoftError
)

val WellnessShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun GiovannaWellnessTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = WellnessShapes,
        content = content
    )
}
