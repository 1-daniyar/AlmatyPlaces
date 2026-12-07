package com.example.almatyplaces.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.almatyplaces.domain.model.AppSettings
import com.example.almatyplaces.domain.model.ThemeMode
import com.example.almatyplaces.domain.usecase.ObserveSettingsUseCase
import com.example.almatyplaces.domain.usecase.SetSortByNameUseCase
import com.example.almatyplaces.domain.usecase.SetThemeModeUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(val settings: AppSettings = AppSettings())

class SettingsViewModel(
    observeSettings: ObserveSettingsUseCase,
    private val setThemeMode: SetThemeModeUseCase,
    private val setSortByName: SetSortByNameUseCase
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = observeSettings()
        .map { SettingsUiState(it) }
        .catch { emit(SettingsUiState()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), SettingsUiState())

    fun onThemeSelected(mode: ThemeMode) {
        viewModelScope.launch { setThemeMode(mode) }
    }

    fun onSortByNameChanged(sortByName: Boolean) {
        viewModelScope.launch { setSortByName(sortByName) }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
