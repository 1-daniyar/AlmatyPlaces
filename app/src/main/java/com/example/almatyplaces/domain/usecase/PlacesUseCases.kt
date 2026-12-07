package com.example.almatyplaces.domain.usecase

import com.example.almatyplaces.domain.model.Place
import com.example.almatyplaces.domain.model.PlaceDraft
import com.example.almatyplaces.domain.repository.FavoritesRepository
import com.example.almatyplaces.domain.repository.PlacesRepository
import com.example.almatyplaces.domain.util.suspendRunCatching
import kotlinx.coroutines.flow.Flow

class ObservePlacesUseCase(private val repository: PlacesRepository) {
    operator fun invoke(): Flow<List<Place>> = repository.observePlaces()
}

class ObservePlaceUseCase(private val repository: PlacesRepository) {
    operator fun invoke(id: Int): Flow<Place?> = repository.observePlace(id)
}

class RefreshPlacesUseCase(private val repository: PlacesRepository) {
    suspend operator fun invoke(): Result<Unit> = suspendRunCatching { repository.refresh() }
}

/** Creates a new place when [id] is null, otherwise updates the place with that id. */
class SavePlaceUseCase(private val repository: PlacesRepository) {
    suspend operator fun invoke(id: Int?, draft: PlaceDraft): Result<Int> = suspendRunCatching {
        if (id == null) {
            repository.addPlace(draft)
        } else {
            repository.updatePlace(id, draft)
            id
        }
    }
}

class DeletePlaceUseCase(
    private val places: PlacesRepository,
    private val favorites: FavoritesRepository
) {
    suspend operator fun invoke(id: Int): Result<Unit> = suspendRunCatching {
        places.deletePlace(id)
        // The favorite entry is only a bookmark: failing to remove it must not fail the delete.
        suspendRunCatching { favorites.remove(id) }.getOrDefault(Unit)
    }
}

class FilterPlacesUseCase {
    operator fun invoke(
        places: List<Place>,
        query: String,
        category: String?,
        sortByName: Boolean
    ): List<Place> {
        val trimmedQuery = query.trim()
        val filtered = places
            .filter { category == null || it.category == category }
            .filter { it.name.contains(trimmedQuery, ignoreCase = true) }
        return if (sortByName) filtered.sortedBy { it.name.lowercase() } else filtered
    }
}
