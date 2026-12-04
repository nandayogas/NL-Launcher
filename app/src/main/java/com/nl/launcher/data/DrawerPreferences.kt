package com.nl.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class SortMode { AZ, RECENT }

private val Context.drawerDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nl_drawer_prefs"
)

class DrawerPreferences(private val context: Context) {

    private val hiddenKey = stringSetPreferencesKey("hidden_apps")
    private val recentKey = stringPreferencesKey("recent_apps")
    private val columnsKey = intPreferencesKey("grid_columns")
    private val sortKey = stringPreferencesKey("sort_mode")

    val hiddenPackages: Flow<Set<String>> = context.drawerDataStore.data
        .map { prefs -> prefs[hiddenKey] ?: emptySet() }

    val recentPackages: Flow<List<String>> = context.drawerDataStore.data
        .map { prefs -> prefs[recentKey].parsePackages() }

    val gridColumns: Flow<Int> = context.drawerDataStore.data
        .map { prefs -> (prefs[columnsKey] ?: DEFAULT_COLUMNS).coerceIn(MIN_COLUMNS, MAX_COLUMNS) }

    val sortMode: Flow<SortMode> = context.drawerDataStore.data
        .map { prefs ->
            prefs[sortKey]?.let { name -> runCatching { SortMode.valueOf(name) }.getOrNull() }
                ?: SortMode.AZ
        }

    suspend fun setHidden(packageName: String, hidden: Boolean) {
        context.drawerDataStore.edit { prefs ->
            val current = prefs[hiddenKey] ?: emptySet()
            prefs[hiddenKey] = if (hidden) current + packageName else current - packageName
        }
    }

    suspend fun recordLaunch(packageName: String) {
        context.drawerDataStore.edit { prefs ->
            val updated = listOf(packageName) + prefs[recentKey].parsePackages().filter { it != packageName }
            prefs[recentKey] = updated.take(MAX_RECENT).joinToString(",")
        }
    }

    suspend fun setGridColumns(columns: Int) {
        context.drawerDataStore.edit { prefs ->
            prefs[columnsKey] = columns.coerceIn(MIN_COLUMNS, MAX_COLUMNS)
        }
    }

    suspend fun setSortMode(mode: SortMode) {
        context.drawerDataStore.edit { prefs -> prefs[sortKey] = mode.name }
    }

    private fun String?.parsePackages(): List<String> =
        this?.split(',')?.filter { it.isNotBlank() }.orEmpty()

    companion object {
        const val MAX_RECENT = 12
        const val DEFAULT_COLUMNS = 4
        const val MIN_COLUMNS = 3
        const val MAX_COLUMNS = 5
    }
}
