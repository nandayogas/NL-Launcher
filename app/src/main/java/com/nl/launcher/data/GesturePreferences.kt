package com.nl.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class DoubleTapAction(val label: String) {
    NONE("Tidak ada"),
    OPEN_DRAWER("Buka drawer"),
    OPEN_SEARCH("Pencarian")
}

private val Context.gestureDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nl_gesture_prefs"
)

class GesturePreferences(private val context: Context) {

    private val doubleTapKey = stringPreferencesKey("double_tap_action")

    val doubleTapAction: Flow<DoubleTapAction> = context.gestureDataStore.data
        .map { prefs ->
            prefs[doubleTapKey]
                ?.let { name -> runCatching { DoubleTapAction.valueOf(name) }.getOrNull() }
                ?: DoubleTapAction.NONE
        }

    suspend fun setDoubleTapAction(action: DoubleTapAction) {
        context.gestureDataStore.edit { prefs -> prefs[doubleTapKey] = action.name }
    }
}
