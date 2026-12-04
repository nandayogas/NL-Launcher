package com.nl.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NlDarkScheme = darkColorScheme(
    primary = NlColors.Cyan,
    onPrimary = NlColors.Obsidian,
    primaryContainer = NlColors.CyanDim,
    onPrimaryContainer = NlColors.SoftWhite,
    secondary = NlColors.Silver,
    onSecondary = NlColors.Obsidian,
    background = NlColors.Obsidian,
    onBackground = NlColors.SoftWhite,
    surface = NlColors.Graphite,
    onSurface = NlColors.SoftWhite,
    surfaceVariant = NlColors.GraphiteLight,
    onSurfaceVariant = NlColors.Silver,
    outline = NlColors.Silver
)

@Composable
fun NlLauncherTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NlDarkScheme,
        content = content
    )
}
