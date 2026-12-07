package com.example.almatyplaces.data.remote

import retrofit2.http.GET

interface PlacesApi {
    @GET("places")
    suspend fun getPlaces(): List<PlaceDto>
}
