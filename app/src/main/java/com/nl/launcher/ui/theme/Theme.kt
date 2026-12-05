package com.nl.launcher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.nl.launcher.data.Appearance
import com.nl.launcher.data.AppearancePreferences
import com.nl.launcher.data.ThemeMode

@Composable
fun NlLauncherTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val prefs = remember(context) { AppearancePreferences(context.applicationContext) }
    val appearance by prefs.appearance.collectAsState(initial = Appearance())

    val systemDark = isSystemInDarkTheme()
    val dark = when (appearance.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    // Terapkan palet setelah komposisi selesai, lalu composable yang membaca NlColors ikut diperbarui.
    SideEffect { NlPalette.apply(dark, appearance.accent) }

    val p = NlPalette.colors
    val scheme = if (dark) {
        darkColorScheme(
            primary = p.accent,
            onPrimary = p.obsidian,
            primaryContainer = p.accent.copy(alpha = 0.2f),
            onPrimaryContainer = p.softWhite,
            secondary = p.silver,
            onSecondary = p.obsidian,
            background = p.obsidian,
            onBackground = p.softWhite,
            surface = p.graphite,
            onSurface = p.softWhite,
            surfaceVariant = p.graphiteLight,
            onSurfaceVariant = p.silver,
            outline = p.silver
        )
    } else {
        lightColorScheme(
            primary = p.accent,
            onPrimary = p.obsidian,
            primaryContainer = p.accent.copy(alpha = 0.2f),
            onPrimaryContainer = p.softWhite,
            secondary = p.silver,
            onSecondary = p.obsidian,
            background = p.obsidian,
            onBackground = p.softWhite,
            surface = p.graphite,
            onSurface = p.softWhite,
            surfaceVariant = p.graphiteLight,
            onSurfaceVariant = p.silver,
            outline = p.silver
        )
    }

    MaterialTheme(
        colorScheme = scheme,
        content = content
    )
}
