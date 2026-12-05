package com.nl.launcher.data

import android.content.Context
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

enum class IconShape(val label: String) {
    CIRCLE("Lingkaran"),
    ROUNDED("Kotak membulat"),
    SQUIRCLE("Squircle")
}

enum class ThemeMode(val label: String) {
    SYSTEM("Sistem"),
    DARK("Gelap"),
    LIGHT("Terang")
}

enum class AccentColor(val label: String) {
    CYAN("Cyan"),
    ORANGE("Oranye"),
    PINK("Pink"),
    GOLD("Emas")
}

data class Appearance(
    val wallpaperPath: String? = null,
    val iconScale: Float = 1f,
    val iconShape: IconShape = IconShape.ROUNDED,
    val labelScale: Float = 1f,
    val homeColumns: Int = 4,
    val dockSlots: Int = 4,
    val blurIntensity: Float = 0.6f,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accent: AccentColor = AccentColor.CYAN,
    /** Package icon pack yang dipakai. Null = ikon asli aplikasi. */
    val iconPack: String? = null
)

const val ICON_SCALE_MIN = 0.8f
const val ICON_SCALE_MAX = 1.3f
const val LABEL_SCALE_MIN = 0.85f
const val LABEL_SCALE_MAX = 1.3f

private val Context.appearanceDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nl_appearance_prefs"
)

class AppearancePreferences(private val context: Context) {

    private val wallpaperKey = stringPreferencesKey("wallpaper_path")
    private val iconScaleKey = floatPreferencesKey("icon_scale")
    private val iconShapeKey = stringPreferencesKey("icon_shape")
    private val labelScaleKey = floatPreferencesKey("label_scale")
    private val homeColumnsKey = intPreferencesKey("home_columns")
    private val dockSlotsKey = intPreferencesKey("dock_slots")
    private val blurKey = floatPreferencesKey("blur_intensity")
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val accentKey = stringPreferencesKey("accent")
    private val iconPackKey = stringPreferencesKey("icon_pack")

    val appearance: Flow<Appearance> = context.appearanceDataStore.data.map { prefs ->
        Appearance(
            wallpaperPath = prefs[wallpaperKey]?.takeIf { File(it).exists() },
            iconScale = (prefs[iconScaleKey] ?: 1f).coerceIn(ICON_SCALE_MIN, ICON_SCALE_MAX),
            iconShape = prefs[iconShapeKey]
                ?.let { name -> runCatching { IconShape.valueOf(name) }.getOrNull() }
                ?: IconShape.ROUNDED,
            labelScale = (prefs[labelScaleKey] ?: 1f).coerceIn(LABEL_SCALE_MIN, LABEL_SCALE_MAX),
            homeColumns = (prefs[homeColumnsKey] ?: 4).coerceIn(4, 5),
            dockSlots = (prefs[dockSlotsKey] ?: 4).coerceIn(3, 5),
            blurIntensity = (prefs[blurKey] ?: 0.6f).coerceIn(0f, 1f),
            themeMode = prefs[themeModeKey]
                ?.let { name -> runCatching { ThemeMode.valueOf(name) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            accent = prefs[accentKey]
                ?.let { name -> runCatching { AccentColor.valueOf(name) }.getOrNull() }
                ?: AccentColor.CYAN,
            iconPack = prefs[iconPackKey]
        )
    }

    /**
     * Menyalin gambar dari galeri ke penyimpanan aplikasi.
     * Nama file memakai timestamp agar cache gambar tidak tertimpa versi lama.
     */
    suspend fun saveWallpaper(source: Uri): Boolean = withContext(Dispatchers.IO) {
        val target = File(context.filesDir, "wallpaper_${System.currentTimeMillis()}.jpg")
        val copied = runCatching {
            context.contentResolver.openInputStream(source)?.use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            } != null
        }.getOrDefault(false)

        if (copied) {
            context.appearanceDataStore.edit { prefs -> prefs[wallpaperKey] = target.absolutePath }
        } else {
            target.delete()
        }
        copied
    }

    suspend fun resetWallpaper() {
        context.appearanceDataStore.edit { prefs -> prefs.remove(wallpaperKey) }
    }

    suspend fun setIconScale(value: Float) = put(iconScaleKey, value.coerceIn(ICON_SCALE_MIN, ICON_SCALE_MAX))
    suspend fun setIconShape(shape: IconShape) = put(iconShapeKey, shape.name)
    suspend fun setLabelScale(value: Float) = put(labelScaleKey, value.coerceIn(LABEL_SCALE_MIN, LABEL_SCALE_MAX))
    suspend fun setHomeColumns(columns: Int) = put(homeColumnsKey, columns.coerceIn(4, 5))
    suspend fun setDockSlots(slots: Int) = put(dockSlotsKey, slots.coerceIn(3, 5))
    suspend fun setBlurIntensity(value: Float) = put(blurKey, value.coerceIn(0f, 1f))
    suspend fun setThemeMode(mode: ThemeMode) = put(themeModeKey, mode.name)
    suspend fun setAccent(accent: AccentColor) = put(accentKey, accent.name)

    suspend fun setIconPack(packageName: String?) {
        context.appearanceDataStore.edit { prefs ->
            if (packageName == null) prefs.remove(iconPackKey) else prefs[iconPackKey] = packageName
        }
    }

    private suspend fun <T> put(key: Preferences.Key<T>, value: T) {
        context.appearanceDataStore.edit { prefs -> prefs[key] = value }
    }
}
