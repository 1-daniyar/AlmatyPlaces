package com.example.almatyplaces.presentation.list

import androidx.annotation.StringRes
import com.example.almatyplaces.domain.model.Place

/** Everything the list screen needs to draw itself. Only val: the state is replaced, not changed. */
data class ListUiState(
    val isLoading: Boolean = true,
    @StringRes val errorRes: Int? = null,
    /** True when the refresh failed but saved places are shown instead. */
    val isShowingCache: Boolean = false,
    val categories: List<String> = emptyList(),
    /** null means "all categories". */
    val selectedCategory: String? = null,
    val searchQuery: String = "",
    val places: List<Place> = emptyList(),
    val favoriteIds: Set<Int> = emptySet(),
    val nearMe: NearMeState = NearMeState.Idle,
    @StringRes val messageRes: Int? = null
)
