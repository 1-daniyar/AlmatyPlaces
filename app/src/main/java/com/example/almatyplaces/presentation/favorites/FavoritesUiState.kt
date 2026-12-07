package com.example.almatyplaces.presentation.favorites

import androidx.annotation.StringRes
import com.example.almatyplaces.domain.model.Place

data class FavoriteItem(val place: Place, val isVisited: Boolean)

data class FavoritesUiState(
    val isLoading: Boolean = true,
    @StringRes val errorRes: Int? = null,
    val items: List<FavoriteItem> = emptyList(),
    @StringRes val messageRes: Int? = null
)
