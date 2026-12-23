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
    primary = HtGreen,
    onPrimary = HtOnGreen,
    primaryContainer = HtGreenContainer,
    onPrimaryContainer = HtOnGreenContainer,
    secondary = HtSage,
    onSecondary = HtBgDark,
    secondaryContainer = HtForest,
    onSecondaryContainer = HtTextDark,
    tertiary = HtGreenBright,
    onTertiary = HtBgDark,
    background = HtBgDark,
    onBackground = HtTextDark,
    surface = HtSurfaceDark,
    onSurface = HtTextDark,
    surfaceVariant = HtSurfaceContainerDark,
    onSurfaceVariant = HtTextSecondaryDark,
    surfaceContainerLowest = HtBgDark,
    surfaceContainerLow = HtSurfaceDark,
    surfaceContainer = HtSurfaceContainerDark,
    surfaceContainerHigh = HtSurfaceHighDark,
    surfaceContainerHighest = HtSurfaceHighestDark,
    outline = HtCharcoalStroke,
    outlineVariant = HtSurfaceHighestDark,
    error = HtError,
    onError = HtOnGreen,
)

private val LightColorScheme = lightColorScheme(
    primary = HtGreenLightPrimary,
    onPrimary = HtOnGreen,
    primaryContainer = HtGreenLightContainer,
    onPrimaryContainer = HtBgDark,
    secondary = HtForest,
    onSecondary = HtOnGreen,
    secondaryContainer = HtSurfaceContainerLight,
    onSecondaryContainer = HtTextLight,
    tertiary = HtGreen,
    onTertiary = HtOnGreen,
    background = HtBgLight,
    onBackground = HtTextLight,
    surface = HtSurfaceLight,
    onSurface = HtTextLight,
    surfaceVariant = HtSurfaceContainerLight,
    onSurfaceVariant = HtTextSecondaryLight,
    surfaceContainerLowest = HtSurfaceLight,
    surfaceContainerLow = HtBgLight,
    surfaceContainer = HtSurfaceContainerLight,
    surfaceContainerHigh = HtSurfaceHighLight,
    surfaceContainerHighest = HtSurfaceHighLight,
    outline = HtCharcoalStrokeLight,
    outlineVariant = HtSurfaceHighLight,
    error = HtError,
    onError = HtOnGreen,
)

val HtShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun HTKeyboardTheme(
    appThemeMode: String = "dark",
    useMyanmarFont: Boolean = true,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (appThemeMode) {
        "light" -> false
        "system" -> isSystemInDarkTheme()
        else -> true
    }

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = htTypography(useMyanmarFont = useMyanmarFont),
        shapes = HtShapes,
        content = content,
    )
}
