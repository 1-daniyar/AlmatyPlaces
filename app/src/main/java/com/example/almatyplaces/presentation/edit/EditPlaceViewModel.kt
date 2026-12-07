package com.example.almatyplaces.presentation.edit

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.almatyplaces.R
import com.example.almatyplaces.domain.model.PlaceDraft
import com.example.almatyplaces.domain.usecase.ObservePlaceUseCase
import com.example.almatyplaces.domain.usecase.ObservePlacesUseCase
import com.example.almatyplaces.domain.usecase.SavePlaceUseCase
import com.example.almatyplaces.presentation.navigation.Routes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val MIN_RATING = 0.0
private const val MAX_RATING = 5.0

/** Create (placeId = Routes.NEW_PLACE_ID) or edit a place made by the user. */
class EditPlaceViewModel(
    placeId: Int,
    private val observePlace: ObservePlaceUseCase,
    observePlaces: ObservePlacesUseCase,
    private val savePlace: SavePlaceUseCase
) : ViewModel() {

    private val editingId: Int? = placeId.takeIf { it != Routes.NEW_PLACE_ID }

    private val local = MutableStateFlow(
        EditPlaceUiState(isNew = editingId == null, isLoading = editingId != null)
    )

    private val categorySuggestions = observePlaces()
        .map { places -> places.map { it.category }.filter { it.isNotBlank() }.distinct().sorted() }
        .catch { emit(emptyList()) }

    val uiState: StateFlow<EditPlaceUiState> = combine(local, categorySuggestions) { state, categories ->
        state.copy(categorySuggestions = categories)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), local.value)

    init {
        if (editingId != null) loadPlace(editingId)
    }

    /** Clears the error messages as soon as the user edits a field. */
    fun onFormEdited() {
        val state = local.value
        if (state.nameErrorRes != null || state.categoryErrorRes != null || state.ratingErrorRes != null) {
            local.update {
                it.copy(nameErrorRes = null, categoryErrorRes = null, ratingErrorRes = null)
            }
        }
    }

    fun onSave(form: PlaceForm) {
        if (local.value.isSaving) return
        val name = form.name.trim()
        val category = form.category.trim()
        val rating = form.rating.trim().replace(',', '.').toDoubleOrNull()
        val ratingInRange = rating != null && rating in MIN_RATING..MAX_RATING

        val nameError = if (name.isEmpty()) R.string.error_name_required else null
        val categoryError = if (category.isEmpty()) R.string.error_category_required else null
        val ratingError = if (ratingInRange) null else R.string.error_rating_range

        if (nameError != null || categoryError != null || ratingError != null || rating == null) {
            local.update {
                it.copy(
                    nameErrorRes = nameError,
                    categoryErrorRes = categoryError,
                    ratingErrorRes = ratingError
                )
            }
            return
        }

        val draft = PlaceDraft(
            name = name,
            category = category,
            rating = rating,
            description = form.description.trim(),
            imageUrl = form.imageUrl.trim()
        )
        local.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            savePlace(editingId, draft).fold(
                onSuccess = { local.update { it.copy(isSaving = false, isSaved = true) } },
                onFailure = { showSaveError() }
            )
        }
    }

    fun onMessageShown() = local.update { it.copy(messageRes = null) }

    private fun loadPlace(id: Int) {
        viewModelScope.launch {
            // Read once: later database changes must not overwrite what the user is typing.
            val place = observePlace(id).catch { emit(null) }.first()
            local.update {
                if (place == null || !place.isCustom) {
                    it.copy(isLoading = false, notFound = true)
                } else {
                    it.copy(
                        isLoading = false,
                        initialForm = PlaceForm(
                            name = place.name,
                            category = place.category,
                            rating = place.rating.toString(),
                            description = place.description,
                            imageUrl = place.imageUrl
                        )
                    )
                }
            }
        }
    }

    private fun showSaveError() = local.update {
        it.copy(isSaving = false, messageRes = R.string.error_place_save)
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
