package com.nl.launcher.ui.theme

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import com.nl.launcher.data.AccentColor

data class PaletteColors(
    val obsidian: Color,
    val graphite: Color,
    val graphiteLight: Color,
    val silver: Color,
    val softWhite: Color,
    val accent: Color
)

/**
 * Palet aktif. Disimpan sebagai state Compose, jadi composable yang membaca warna
 * otomatis dihitung ulang saat tema atau accent berubah.
 */
object NlPalette {

    private val state = mutableStateOf(darkPalette(AccentColor.CYAN.toColor()))

    val colors: PaletteColors
        get() = state.value

    fun apply(dark: Boolean, accent: AccentColor) {
        val next = if (dark) darkPalette(accent.toColor()) else lightPalette(accent.toColor())
        if (state.value != next) state.value = next
    }

    private fun darkPalette(accent: Color) = PaletteColors(
        obsidian = Color(0xFF0A0A0C),
        graphite = Color(0xFF1C1D21),
        graphiteLight = Color(0xFF2A2B30),
        silver = Color(0xFFB8BCC4),
        softWhite = Color(0xFFF4F5F7),
        accent = accent
    )

    private fun lightPalette(accent: Color) = PaletteColors(
        obsidian = Color(0xFFF5F6F8),
        graphite = Color(0xFFE7E9ED),
        graphiteLight = Color(0xFFD5D9E0),
        silver = Color(0xFF5A606B),
        softWhite = Color(0xFF101216),
        accent = accent
    )
}

fun AccentColor.toColor(): Color = when (this) {
    AccentColor.CYAN -> Color(0xFF22D3EE)
    AccentColor.ORANGE -> Color(0xFFFF8A3D)
    AccentColor.PINK -> Color(0xFFFF4FA3)
    AccentColor.GOLD -> Color(0xFFE8C468)
}

/** Akses warna singkat untuk seluruh UI. Nilainya selalu mengikuti [NlPalette]. */
object NlColors {
    val Obsidian: Color get() = NlPalette.colors.obsidian
    val Graphite: Color get() = NlPalette.colors.graphite
    val GraphiteLight: Color get() = NlPalette.colors.graphiteLight
    val Silver: Color get() = NlPalette.colors.silver
    val SoftWhite: Color get() = NlPalette.colors.softWhite
    val Cyan: Color get() = NlPalette.colors.accent
    val CyanDim: Color get() = NlPalette.colors.accent.copy(alpha = 0.2f)
}
