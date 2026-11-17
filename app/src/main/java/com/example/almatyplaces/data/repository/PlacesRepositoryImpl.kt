// D
package com.example.almatyplaces.data.repository

import com.example.almatyplaces.data.remote.PlacesApi
import com.example.almatyplaces.data.remote.toPlace
import com.example.almatyplaces.domain.model.Place
import com.example.almatyplaces.domain.repository.PlacesRepository

// R4 impl
class PlacesRepositoryImpl(private val api: PlacesApi) : PlacesRepository {
    override suspend fun getPlaces(): List<Place> =
        // R1
        api.getPlaces().map { it.toPlace()  }
}