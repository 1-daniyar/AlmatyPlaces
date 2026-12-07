package com.example.almatyplaces.data.repository

import com.example.almatyplaces.data.local.PlaceDao
import com.example.almatyplaces.data.mapper.toDomain
import com.example.almatyplaces.data.mapper.toEntity
import com.example.almatyplaces.data.mapper.toEntityOrNull
import com.example.almatyplaces.data.remote.PlacesApi
import com.example.almatyplaces.domain.model.Place
import com.example.almatyplaces.domain.model.PlaceDraft
import com.example.almatyplaces.domain.repository.PlacesRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Room is the single source of truth: the API only refreshes the cache. */
class PlacesRepositoryImpl(
    private val api: PlacesApi,
    private val dao: PlaceDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : PlacesRepository {

    override fun observePlaces(): Flow<List<Place>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observePlace(id: Int): Flow<Place?> =
        dao.observeById(id).map { it?.toDomain() }

    override suspend fun refresh() = withContext(ioDispatcher) {
        val remote = api.getPlaces().mapNotNull { it.toEntityOrNull() }
        dao.replaceRemote(remote)
    }

    override suspend fun addPlace(draft: PlaceDraft): Int = withContext(ioDispatcher) {
        val newId = maxOf(dao.maxCustomId(), CUSTOM_ID_BASE) + 1
        dao.upsert(draft.toEntity(newId))
        newId
    }

    override suspend fun updatePlace(id: Int, draft: PlaceDraft) = withContext(ioDispatcher) {
        dao.upsert(draft.toEntity(id))
    }

    override suspend fun deletePlace(id: Int) = withContext(ioDispatcher) {
        dao.deleteById(id)
    }

    private companion object {
        // Ids of user places start here, so they never collide with ids from the API.
        const val CUSTOM_ID_BASE = 1_000_000
    }
}
