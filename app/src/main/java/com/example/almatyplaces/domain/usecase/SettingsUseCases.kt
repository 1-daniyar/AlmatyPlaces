package com.example.almatyplaces.domain.usecase

import com.example.almatyplaces.domain.model.AppSettings
import com.example.almatyplaces.domain.model.ThemeMode
import com.example.almatyplaces.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow

class ObserveSettingsUseCase(private val repository: SettingsRepository) {
    operator fun invoke(): Flow<AppSettings> = repository.settings
}

class SetThemeModeUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(mode: ThemeMode) = repository.setThemeMode(mode)
}

class SetSortByNameUseCase(private val repository: SettingsRepository) {
    suspend operator fun invoke(sortByName: Boolean) = repository.setSortByName(sortByName)
}
