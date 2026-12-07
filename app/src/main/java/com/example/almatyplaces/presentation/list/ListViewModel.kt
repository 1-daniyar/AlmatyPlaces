package com.example.almatyplaces.presentation.list

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.almatyplaces.R
import com.example.almatyplaces.domain.model.AppSettings
import com.example.almatyplaces.domain.model.LocationException
import com.example.almatyplaces.domain.model.LocationFailure
import com.example.almatyplaces.domain.model.Place
import com.example.almatyplaces.domain.usecase.FilterPlacesUseCase
import com.example.almatyplaces.domain.usecase.GetCurrentCityUseCase
import com.example.almatyplaces.domain.usecase.ObserveFavoritesUseCase
import com.example.almatyplaces.domain.usecase.ObservePlacesUseCase
import com.example.almatyplaces.domain.usecase.ObserveSettingsUseCase
import com.example.almatyplaces.domain.usecase.RefreshPlacesUseCase
import com.example.almatyplaces.domain.usecase.SignOutUseCase
import com.example.almatyplaces.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What only this screen knows; places, favorites and settings come from the data layer. */
private data class LocalState(
    val query: String = "",
    val category: String? = null,
    val isRefreshing: Boolean = true,
    val refreshFailed: Boolean = false,
    val nearMe: NearMeState = NearMeState.Idle,
    @StringRes val messageRes: Int? = null
)

class ListViewModel(
    observePlaces: ObservePlacesUseCase,
    observeFavorites: ObserveFavoritesUseCase,
    observeSettings: ObserveSettingsUseCase,
    private val refreshPlaces: RefreshPlacesUseCase,
    private val filterPlaces: FilterPlacesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val getCurrentCity: GetCurrentCityUseCase,
    private val signOut: SignOutUseCase
) : ViewModel() {

    private val local = MutableStateFlow(LocalState())

    private val allPlaces = observePlaces().catch {
        showMessage(R.string.error_places_read)
        emit(emptyList())
    }

    private val favoriteIds = observeFavorites()
        .map { favorites -> favorites.map { it.placeId }.toSet() }
        .onStart { emit(emptySet()) }
        .catch {
            showMessage(R.string.error_favorites_load)
            emit(emptySet())
        }

    private val settings = observeSettings().catch { emit(AppSettings()) }

    val uiState: StateFlow<ListUiState> = combine(
        local, allPlaces, favoriteIds, settings
    ) { state, places, favorites, appSettings ->
        ListUiState(
            isLoading = state.isRefreshing && places.isEmpty(),
            errorRes = if (state.refreshFailed && places.isEmpty()) R.string.list_error_load else null,
            isShowingCache = state.refreshFailed && places.isNotEmpty(),
            categories = places.map { it.category }.filter { it.isNotBlank() }.distinct().sorted(),
            selectedCategory = state.category,
            searchQuery = state.query,
            places = filterPlaces(places, state.query, state.category, appSettings.sortByName),
            favoriteIds = favorites,
            nearMe = state.nearMe,
            messageRes = state.messageRes
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), ListUiState())

    init {
        refresh()
    }

    fun onSearchChange(query: String) = local.update { it.copy(query = query) }

    fun onCategorySelected(category: String?) = local.update { it.copy(category = category) }

    fun onRetry() = refresh()

    fun onFavoriteClick(place: Place) {
        val isFavorite = place.id in uiState.value.favoriteIds
        viewModelScope.launch {
            toggleFavorite(place, isFavorite).fold(
                onSuccess = { nowFavorite ->
                    showMessage(
                        if (nowFavorite) R.string.message_favorite_added else R.string.message_favorite_removed
                    )
                },
                onFailure = { showMessage(R.string.error_favorite_update) }
            )
        }
    }

    fun onLocationPermissionGranted() {
        if (local.value.nearMe == NearMeState.Loading) return
        local.update { it.copy(nearMe = NearMeState.Loading) }
        viewModelScope.launch {
            val next: NearMeState = getCurrentCity().fold(
                onSuccess = { city -> NearMeState.Success(city) },
                onFailure = { error -> NearMeState.Error(error.toLocationMessage()) }
            )
            local.update { it.copy(nearMe = next) }
        }
    }

    fun onLocationPermissionDenied() = local.update { it.copy(nearMe = NearMeState.PermissionDenied) }

    fun onSignOutClick() = signOut()

    fun onMessageShown() = local.update { it.copy(messageRes = null) }

    private fun refresh() {
        viewModelScope.launch {
            local.update { it.copy(isRefreshing = true, refreshFailed = false) }
            val result = refreshPlaces()
            local.update { it.copy(isRefreshing = false, refreshFailed = result.isFailure) }
        }
    }

    private fun showMessage(@StringRes messageRes: Int) = local.update { it.copy(messageRes = messageRes) }

    private fun Throwable.toLocationMessage(): Int =
        when ((this as? LocationException)?.failure) {
            LocationFailure.NoPermission -> R.string.near_me_error_permission
            LocationFailure.Unavailable -> R.string.near_me_error_unavailable
            LocationFailure.CityNotFound -> R.string.near_me_error_city
            LocationFailure.Network -> R.string.near_me_error_network
            else -> R.string.near_me_error_unknown
        }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
