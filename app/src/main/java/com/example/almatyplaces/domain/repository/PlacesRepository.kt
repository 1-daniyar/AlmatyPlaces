package com.example.almatyplaces.domain.repository

import com.example.almatyplaces.domain.model.Place
import com.example.almatyplaces.domain.model.PlaceDraft
import kotlinx.coroutines.flow.Flow

interface PlacesRepository {
    fun observePlaces(): Flow<List<Place>>
    fun observePlace(id: Int): Flow<Place?>

    /** Loads places from the remote API into the local cache. Throws on network errors. */
    suspend fun refresh()

    suspend fun addPlace(draft: PlaceDraft): Int
    suspend fun updatePlace(id: Int, draft: PlaceDraft)
    suspend fun deletePlace(id: Int)
}
