package com.galaxyos.launcher.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Design tokens from the Phase 0 package, section 4.4. Dark only in v0.1. */
object GalaxyColors {
    val Background = Color(0xFF05070B)
    val Surface = Color(0xFF0B1220)
    val Accent = Color(0xFF00D9FF)
    val AccentSecondary = Color(0xFF247BFF)
    val Text = Color(0xFFF5F8FC)
    val TextSecondary = Color(0xFF8B98A9)
    val Border = Color(0xFF1C2738)
}

private val GalaxyScheme = darkColorScheme(
    primary = GalaxyColors.Accent,
    onPrimary = GalaxyColors.Background,
    secondary = GalaxyColors.AccentSecondary,
    onSecondary = GalaxyColors.Text,
    background = GalaxyColors.Background,
    onBackground = GalaxyColors.Text,
    surface = GalaxyColors.Surface,
    onSurface = GalaxyColors.Text,
    surfaceVariant = GalaxyColors.Surface,
    onSurfaceVariant = GalaxyColors.TextSecondary,
    surfaceContainer = GalaxyColors.Surface,
    outline = GalaxyColors.Border,
    outlineVariant = GalaxyColors.Border,
)

@Composable
fun GalaxyTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = GalaxyScheme, content = content)
}
