package com.nl.launcher.ui.theme

import androidx.compose.runtime.compositionLocalOf
import com.nl.launcher.data.Appearance

/** Pengaturan tampilan yang aktif. Disediakan di HomeScreen agar ikon, dock, dan wallpaper ikut berubah. */
val LocalAppearance = compositionLocalOf { Appearance() }
