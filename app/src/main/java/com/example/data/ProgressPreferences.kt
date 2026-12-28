package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.rootGuruDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "rootguru_prefs",
)

class ProgressPreferences(private val context: Context) {

    private val completedStepsKey = stringSetPreferencesKey("completed_step_ids")
    private val darkThemeKey = booleanPreferencesKey("dark_theme_enabled")

    val completedStepsFlow: Flow<Set<String>> = context.rootGuruDataStore.data.map { prefs ->
        prefs[completedStepsKey] ?: emptySet()
    }

    val darkThemeFlow: Flow<Boolean> = context.rootGuruDataStore.data.map { prefs ->
        prefs[darkThemeKey] ?: true
    }

    suspend fun toggleStep(stepId: String) {
        context.rootGuruDataStore.edit { prefs ->
            val current = prefs[completedStepsKey]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(stepId)) {
                current.remove(stepId)
            }
            prefs[completedStepsKey] = current
        }
    }

    suspend fun resetSteps() {
        context.rootGuruDataStore.edit { prefs ->
            prefs[completedStepsKey] = emptySet()
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.rootGuruDataStore.edit { prefs ->
            prefs[darkThemeKey] = enabled
        }
    }
}
