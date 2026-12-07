package com.example.almatyplaces.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.almatyplaces.R
import com.example.almatyplaces.domain.model.Place
import com.example.almatyplaces.domain.usecase.ObserveFavoritesUseCase
import com.example.almatyplaces.domain.usecase.ObservePlacesUseCase
import com.example.almatyplaces.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class FavoritesViewModel(
    observeFavorites: ObserveFavoritesUseCase,
    observePlaces: ObservePlacesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase
) : ViewModel() {

    private val retryCount = MutableStateFlow(0)
    private val message = MutableStateFlow<Int?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val content: Flow<FavoritesUiState> = retryCount.flatMapLatest {
        combine(observeFavorites(), observePlaces()) { favorites, places ->
            val placesById = places.associateBy { it.id }
            val items = favorites.mapNotNull { favorite ->
                placesById[favorite.placeId]?.let { FavoriteItem(it, favorite.visited) }
            }
            FavoritesUiState(isLoading = false, items = items)
        }
            .onStart { emit(FavoritesUiState(isLoading = true)) }
            .catch { emit(FavoritesUiState(isLoading = false, errorRes = R.string.error_favorites_load)) }
    }

    val uiState: StateFlow<FavoritesUiState> = combine(content, message) { state, messageRes ->
        state.copy(messageRes = messageRes)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), FavoritesUiState())

    fun onRetry() = retryCount.update { it + 1 }

    fun onRemoveFavorite(place: Place) {
        viewModelScope.launch {
            toggleFavorite(place, isFavorite = true).fold(
                onSuccess = { message.value = R.string.message_favorite_removed },
                onFailure = { message.value = R.string.error_favorite_update }
            )
        }
    }

    fun onMessageShown() {
        message.value = null
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
