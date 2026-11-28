package com.example.weatherapp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = WeatherCyan,
    onPrimary = WeatherNavy,
    secondary = Color(0xFF93C5FD),
    tertiary = WeatherAmber,
    background = WeatherNavy,
    surface = WeatherNavy,
    surfaceVariant = WeatherSurfaceDark,
    onBackground = WeatherTextDark,
    onSurface = WeatherTextDark,
    onSurfaceVariant = Color(0xFFB8C4D6)
)

private val LightColorScheme = lightColorScheme(
    primary = WeatherBlue,
    onPrimary = Color.White,
    secondary = Color(0xFF0EA5E9),
    tertiary = WeatherAmber,
    background = WeatherCloud,
    surface = Color.White,
    surfaceVariant = WeatherSky,
    onBackground = WeatherInk,
    onSurface = WeatherInk,
    onSurfaceVariant = WeatherMuted
)

@Composable
fun WeatherAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
