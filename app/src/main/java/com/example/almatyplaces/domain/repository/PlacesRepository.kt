package com.example.almatyplaces.domain.repository

import com.example.almatyplaces.domain.model.Place

interface PlacesRepository {
    // R4 interface
    suspend fun getPlaces(): List<Place>
}