package com.desani.zender.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ZenderDarkColorScheme = darkColorScheme(
    primary = ZenderBlueLight,
    onPrimary = Color(0xFF04132B),
    primaryContainer = ZenderIndigo,
    onPrimaryContainer = Color.White,
    secondary = ZenderPurple,
    onSecondary = Color.White,
    secondaryContainer = ZenderIndigoDark,
    onSecondaryContainer = Color(0xFFE0E7FF),
    tertiary = ZenderVioletAccent,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkOnSurfaceVariant,
    error = ZenderErrorRed,
    onError = Color.White
)

private val ZenderLightColorScheme = lightColorScheme(
    primary = ZenderIndigo,
    onPrimary = Color.White,
    primaryContainer = LightSurfaceElevated,
    onPrimaryContainer = ZenderIndigoDark,
    secondary = ZenderPurple,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3E8FF),
    onSecondaryContainer = Color(0xFF4C1D95),
    tertiary = ZenderBlue,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceElevated,
    onSurfaceVariant = LightOnSurfaceVariant,
    error = ZenderErrorRed,
    onError = Color.White
)

@Composable
fun ZenderTheme(
    themeMode: String = "DARK",
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode.uppercase()) {
        "LIGHT" -> false
        "DARK" -> true
        else -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) ZenderDarkColorScheme else ZenderLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ZenderTypography,
        content = content
    )
}
