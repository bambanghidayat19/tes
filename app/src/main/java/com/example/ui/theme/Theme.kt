package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

private val PadDarkColorScheme = darkColorScheme(
    primary = MacBlue,
    onPrimary = DarkOnSurface,
    secondary = MacIndigo,
    tertiary = MacTeal,
    background = DarkSurface,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    error = TrafficRed,
)

private val PadLightColorScheme = lightColorScheme(
    primary = MacBlueLight,
    onPrimary = LightSurface,
    secondary = MacIndigo,
    tertiary = MacTeal,
    background = LightSurface,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    error = TrafficRed,
)

val PadOSShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

val LocalMacGlass = staticCompositionLocalOf { DarkMacGlassColors }

@Composable
fun PadOSDesktopTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) PadDarkColorScheme else PadLightColorScheme
    val glassColors = if (darkTheme) DarkMacGlassColors else LightMacGlassColors

    CompositionLocalProvider(LocalMacGlass provides glassColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PadOSTypography,
            shapes = PadOSShapes,
            content = content,
        )
    }
}
