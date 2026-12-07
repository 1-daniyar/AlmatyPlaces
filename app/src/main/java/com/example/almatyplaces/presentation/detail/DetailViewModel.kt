package com.example.almatyplaces.presentation.detail

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.almatyplaces.R
import com.example.almatyplaces.domain.model.Favorite
import com.example.almatyplaces.domain.model.Place
import com.example.almatyplaces.domain.usecase.DeletePlaceUseCase
import com.example.almatyplaces.domain.usecase.ObserveFavoritesUseCase
import com.example.almatyplaces.domain.usecase.ObservePlaceUseCase
import com.example.almatyplaces.domain.usecase.SetVisitedUseCase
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

private data class LocalState(
    val isDeleted: Boolean = false,
    @StringRes val messageRes: Int? = null
)

private sealed interface Source {
    data object Loading : Source
    data object Failed : Source
    data class Loaded(val place: Place?, val favorite: Favorite?) : Source
}

class DetailViewModel(
    private val placeId: Int,
    observePlace: ObservePlaceUseCase,
    observeFavorites: ObserveFavoritesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val setVisited: SetVisitedUseCase,
    private val deletePlace: DeletePlaceUseCase
) : ViewModel() {

    private val local = MutableStateFlow(LocalState())
    private val retryCount = MutableStateFlow(0)

    // A favorites problem must not hide the place itself, so that flow falls back to an empty list.
    private val favorites: Flow<List<Favorite>> = observeFavorites().catch {
        showMessage(R.string.error_favorites_load)
        emit(emptyList())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private val source: Flow<Source> = retryCount.flatMapLatest {
        combine<Place?, List<Favorite>, Source>(observePlace(placeId), favorites) { place, list ->
            Source.Loaded(place, list.firstOrNull { it.placeId == placeId })
        }
            .onStart { emit(Source.Loading) }
            .catch { emit(Source.Failed) }
    }

    val uiState: StateFlow<DetailUiState> = combine(source, local) { source, local ->
        when (source) {
            Source.Loading -> DetailUiState(isLoading = true)
            Source.Failed -> DetailUiState(isLoading = false, errorRes = R.string.error_place_read)
            is Source.Loaded -> DetailUiState(
                isLoading = false,
                place = source.place,
                isFavorite = source.favorite != null,
                isVisited = source.favorite?.visited == true,
                isDeleted = local.isDeleted,
                messageRes = local.messageRes
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DetailUiState())

    fun onRetry() = retryCount.update { it + 1 }

    fun onFavoriteClick() {
        val place = uiState.value.place ?: return
        val isFavorite = uiState.value.isFavorite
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

    fun onVisitedToggle() {
        val newValue = !uiState.value.isVisited
        viewModelScope.launch {
            setVisited(placeId, newValue).onFailure { showMessage(R.string.error_visited_update) }
        }
    }

    fun onDeleteConfirmed() {
        viewModelScope.launch {
            deletePlace(placeId).fold(
                onSuccess = { local.update { it.copy(isDeleted = true) } },
                onFailure = { showMessage(R.string.error_place_delete) }
            )
        }
    }

    fun onMessageShown() = local.update { it.copy(messageRes = null) }

    private fun showMessage(@StringRes messageRes: Int) = local.update { it.copy(messageRes = messageRes) }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
