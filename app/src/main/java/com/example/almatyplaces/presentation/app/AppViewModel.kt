package com.example.almatyplaces.presentation.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.almatyplaces.domain.model.ThemeMode
import com.example.almatyplaces.domain.usecase.IsSignedInUseCase
import com.example.almatyplaces.domain.usecase.LogScreenUseCase
import com.example.almatyplaces.domain.usecase.ObserveSettingsUseCase
import com.example.almatyplaces.domain.usecase.SyncPushTokenUseCase
import com.example.almatyplaces.presentation.navigation.Routes
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AppUiState(
    val startDestination: String,
    val themeMode: ThemeMode = ThemeMode.System
)

/** App-wide state: the first screen (the saved session), the theme, and screen analytics. */
class AppViewModel(
    isSignedIn: IsSignedInUseCase,
    observeSettings: ObserveSettingsUseCase,
    syncPushToken: SyncPushTokenUseCase,
    private val logScreen: LogScreenUseCase
) : ViewModel() {

    // Firebase keeps the session after a restart, so a signed-in user skips the login screen.
    private val startDestination = if (isSignedIn()) Routes.LIST else Routes.LOGIN

    val uiState: StateFlow<AppUiState> = observeSettings()
        .map { AppUiState(startDestination, it.themeMode) }
        .catch { emit(AppUiState(startDestination)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), AppUiState(startDestination))

    init {
        viewModelScope.launch { syncPushToken() }
    }

    fun onDestinationChanged(route: String?) {
        if (route != null) logScreen(route.substringBefore('/').substringBefore('?'))
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
