// P
package com.example.almatyplaces.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.almatyplaces.domain.model.ALL_CATEGORIES
import com.example.almatyplaces.domain.repository.PlacesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "LifecycleDemo"

class PlacesViewModel(
    private val repository: PlacesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlacesUiState())
    val uiState: StateFlow<PlacesUiState> = _uiState.asStateFlow()

    init {
        Log.d(TAG, "ViewModel init (создан)")
        loadPlaces()
    }

    fun onSearchChange(query: String) {
        _uiState.update { it.copy(searchQuery = query).withLists() }
    }

    fun onCategorySelected(category: String) {
        _uiState.update { it.copy(selectedCategory = category).withLists() }
    }

    fun onFavoriteClick(id: Int) {
        _uiState.update { state ->
            val newFavorites =
                if (id in state.favoriteIds) state.favoriteIds - id else state.favoriteIds + id
            state.copy(favoriteIds = newFavorites).withLists()
        }
    }

    // Кнопка Retry
    fun onRetry() {
        loadPlaces()
    }

    private fun loadPlaces() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            // R2
            try {
                val loaded = repository.getPlaces()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        categories = listOf(ALL_CATEGORIES) + loaded.map { p -> p.category }.distinct(),
                        placesById = loaded.associateBy { p -> p.id }
                    ).withLists()
                }
                // R3
            } catch (e: Exception) {
                Log.e(TAG, "Ошибка загрузки", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Не удалось загрузить данные. Проверьте интернет."
                    )
                }
            }
        }
    }

    private fun PlacesUiState.withLists(): PlacesUiState {
        val visible = placesById.values
            .filter { selectedCategory == ALL_CATEGORIES || it.category == selectedCategory }
            .filter { it.name.contains(searchQuery.trim(), ignoreCase = true) }
        val favorites = placesById.values.filter { it.id in favoriteIds }
        return copy(visiblePlaces = visible, favoritePlaces = favorites)
    }

    override fun onCleared() {
        Log.d(TAG, "ViewModel onCleared (уничтожен)")
        super.onCleared()
    }
}