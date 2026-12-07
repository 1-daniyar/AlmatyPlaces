package com.example.almatyplaces.presentation.detail

import androidx.annotation.StringRes
import com.example.almatyplaces.domain.model.Place

data class DetailUiState(
    val isLoading: Boolean = true,
    @StringRes val errorRes: Int? = null,
    /** null after loading means the place does not exist (for example, it was deleted). */
    val place: Place? = null,
    val isFavorite: Boolean = false,
    val isVisited: Boolean = false,
    val isDeleted: Boolean = false,
    @StringRes val messageRes: Int? = null
)
