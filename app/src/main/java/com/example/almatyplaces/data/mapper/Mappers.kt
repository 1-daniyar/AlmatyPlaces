package com.example.almatyplaces.data.mapper

import com.example.almatyplaces.data.local.PlaceEntity
import com.example.almatyplaces.data.remote.FavoriteDto
import com.example.almatyplaces.data.remote.PlaceDto
import com.example.almatyplaces.domain.model.Favorite
import com.example.almatyplaces.domain.model.Place
import com.example.almatyplaces.domain.model.PlaceDraft

/** Returns null when the server sent a place without an id or a name. */
fun PlaceDto.toEntityOrNull(): PlaceEntity? {
    val safeId = id ?: return null
    val safeName = name?.takeIf { it.isNotBlank() } ?: return null
    return PlaceEntity(
        id = safeId,
        name = safeName,
        category = category.orEmpty(),
        rating = rating ?: 0.0,
        description = description.orEmpty(),
        imageUrl = imageUrl.orEmpty(),
        isCustom = false
    )
}

fun PlaceEntity.toDomain() = Place(
    id = id,
    name = name,
    category = category,
    rating = rating,
    description = description,
    imageUrl = imageUrl,
    isCustom = isCustom
)

fun PlaceDraft.toEntity(id: Int) = PlaceEntity(
    id = id,
    name = name,
    category = category,
    rating = rating,
    description = description,
    imageUrl = imageUrl,
    isCustom = true
)

fun FavoriteDto.toDomain() = Favorite(
    placeId = placeId,
    name = name,
    visited = visited,
    createdAtMillis = createdAt?.toDate()?.time
)
