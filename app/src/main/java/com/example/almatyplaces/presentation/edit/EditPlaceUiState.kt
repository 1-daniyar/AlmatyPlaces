package com.example.almatyplaces.presentation.edit

import androidx.annotation.StringRes

/** Text the user typed in the form. Rating stays a String until it is validated. */
data class PlaceForm(
    val name: String = "",
    val category: String = "",
    val rating: String = "",
    val description: String = "",
    val imageUrl: String = ""
)

data class EditPlaceUiState(
    val isNew: Boolean = true,
    /** True while the place to edit is being read from the database. */
    val isLoading: Boolean = false,
    val notFound: Boolean = false,
    val initialForm: PlaceForm = PlaceForm(),
    val categorySuggestions: List<String> = emptyList(),
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    @StringRes val nameErrorRes: Int? = null,
    @StringRes val categoryErrorRes: Int? = null,
    @StringRes val ratingErrorRes: Int? = null,
    @StringRes val messageRes: Int? = null
)
