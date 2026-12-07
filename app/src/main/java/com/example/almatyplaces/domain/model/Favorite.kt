package com.example.almatyplaces.domain.model

data class Favorite(
    val placeId: Int,
    val name: String,
    val visited: Boolean,
    val createdAtMillis: Long?
)
