package com.example.almatyplaces.domain.repository

import com.example.almatyplaces.domain.model.AppSettings
import com.example.almatyplaces.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppSettings>
    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setSortByName(sortByName: Boolean)
}
