package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MusicDjDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = StudioBg,
    primaryContainer = StudioSurfaceBright,
    onPrimaryContainer = NeonCyan,
    secondary = StudioEmerald,
    onSecondary = StudioBg,
    secondaryContainer = StudioSurfaceElevated,
    onSecondaryContainer = StudioEmerald,
    tertiary = StudioAmber,
    onTertiary = StudioBg,
    error = StudioCrimson,
    onError = TextPrimary,
    background = StudioBg,
    onBackground = TextPrimary,
    surface = StudioSurface,
    onSurface = TextPrimary,
    surfaceVariant = StudioSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = StudioBorder,
    outlineVariant = StudioGridLine
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MusicDjDarkColorScheme,
        typography = Typography,
        content = content
    )
}
