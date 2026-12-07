package com.example.almatyplaces.data.remote

/** JSON model of the REST API. Every field is nullable because the server data is not trusted. */
data class PlaceDto(
    val id: Int? = null,
    val name: String? = null,
    val category: String? = null,
    val rating: Double? = null,
    val description: String? = null,
    val imageUrl: String? = null
)
