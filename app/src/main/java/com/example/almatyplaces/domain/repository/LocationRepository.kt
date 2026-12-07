package com.example.almatyplaces.domain.repository

interface LocationRepository {
    /** Returns the name of the city where the user is. Throws LocationException on failure. */
    suspend fun getCurrentCity(): String
}
