package com.example.almatyplaces.presentation.preview

import com.example.almatyplaces.R
import com.example.almatyplaces.domain.model.Place
import com.example.almatyplaces.presentation.list.ListUiState

// Fake data used only by @Preview, so any state can be seen without running the app.

val previewPlaces = listOf(
    Place(1, "Парк Первого Президента", "Парки", 4.8, "Большой городской парк с аллеями и прудами.", "https://picsum.photos/seed/p1/400/300"),
    Place(5, "Центральный государственный музей", "Музеи", 4.7, "Крупнейший музей страны.", "https://picsum.photos/seed/p5/400/300"),
    Place(8, "Кофейня «Арбат»", "Кафе", 4.3, "Уютная кофейня на пешеходной улице.", "https://picsum.photos/seed/p8/400/300"),
    Place(1_000_001, "Моя смотровая площадка", "Парки", 5.0, "Место, которое я добавил сам.", "", isCustom = true)
)

private val previewCategories = listOf("Кафе", "Музеи", "Парки")

val previewContentState = ListUiState(
    isLoading = false,
    categories = previewCategories,
    places = previewPlaces,
    favoriteIds = setOf(1)
)

val previewLoadingState = ListUiState(isLoading = true)

val previewEmptyState = ListUiState(
    isLoading = false,
    categories = previewCategories,
    searchQuery = "xyz",
    places = emptyList()
)

val previewErrorState = ListUiState(
    isLoading = false,
    errorRes = R.string.list_error_load
)
