package com.example.almatyplaces.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.almatyplaces.domain.model.AppSettings
import com.example.almatyplaces.domain.model.ThemeMode
import com.example.almatyplaces.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

class SettingsRepositoryImpl(private val store: DataStore<Preferences>) : SettingsRepository {

    override val settings: Flow<AppSettings> = store.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs ->
            AppSettings(
                themeMode = ThemeMode.entries.firstOrNull { it.name == prefs[THEME_KEY] }
                    ?: ThemeMode.System,
                sortByName = prefs[SORT_KEY] ?: false
            )
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        store.edit { it[THEME_KEY] = mode.name }
    }

    override suspend fun setSortByName(sortByName: Boolean) {
        store.edit { it[SORT_KEY] = sortByName }
    }

    private companion object {
        val THEME_KEY = stringPreferencesKey("theme_mode")
        val SORT_KEY = booleanPreferencesKey("sort_by_name")
    }
}
