package com.example.almatyplaces.domain.repository

import com.example.almatyplaces.domain.model.Favorite
import com.example.almatyplaces.domain.model.Place
import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    fun observe(): Flow<List<Favorite>>
    suspend fun add(place: Place)
    suspend fun remove(placeId: Int)
    suspend fun setVisited(placeId: Int, visited: Boolean)
}
