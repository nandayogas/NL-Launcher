package com.nl.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nl_launcher_prefs"
)

class LauncherPreferences(private val context: Context) {

    private val onboardingDoneKey = booleanPreferencesKey("onboarding_done")

    val onboardingDone: Flow<Boolean> = context.launcherDataStore.data
        .map { prefs -> prefs[onboardingDoneKey] ?: false }

    suspend fun setOnboardingDone(done: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[onboardingDoneKey] = done
        }
    }
}
