package com.example.almatyplaces.domain.usecase

import com.example.almatyplaces.domain.model.Favorite
import com.example.almatyplaces.domain.model.Place
import com.example.almatyplaces.domain.repository.AnalyticsRepository
import com.example.almatyplaces.domain.repository.FavoritesRepository
import com.example.almatyplaces.domain.util.suspendRunCatching
import kotlinx.coroutines.flow.Flow

class ObserveFavoritesUseCase(private val repository: FavoritesRepository) {
    operator fun invoke(): Flow<List<Favorite>> = repository.observe()
}

/** Adds the place to favorites, or removes it when it is already there. Returns the new state. */
class ToggleFavoriteUseCase(
    private val repository: FavoritesRepository,
    private val analytics: AnalyticsRepository
) {
    suspend operator fun invoke(place: Place, isFavorite: Boolean): Result<Boolean> =
        suspendRunCatching {
            if (isFavorite) {
                repository.remove(place.id)
            } else {
                repository.add(place)
                analytics.logFavoriteAdded(place.id)
            }
            !isFavorite
        }
}

class SetVisitedUseCase(
    private val repository: FavoritesRepository,
    private val analytics: AnalyticsRepository
) {
    suspend operator fun invoke(placeId: Int, visited: Boolean): Result<Unit> = suspendRunCatching {
        repository.setVisited(placeId, visited)
        if (visited) analytics.logPlaceVisited(placeId)
    }
}
