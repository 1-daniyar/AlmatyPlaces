package com.example.almatyplaces.data.remote

import com.example.almatyplaces.domain.model.Place

data class PlaceDto(
    val id: Int,
    val name: String,
    val category: String,
    val rating: Double,
    val description: String,
    val imageUrl: String
)

fun PlaceDto.toPlace() = Place(
    id = id,
    name = name,
    category = category,
    rating = rating,
    description = description,
    imageUrl = imageUrl
)