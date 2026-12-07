package com.example.almatyplaces.domain.model

/** A place shown in the app. [isCustom] is true for places created by the user. */
data class Place(
    val id: Int,
    val name: String,
    val category: String,
    val rating: Double,
    val description: String,
    val imageUrl: String,
    val isCustom: Boolean = false
)

/** User input for creating or editing a place. */
data class PlaceDraft(
    val name: String,
    val category: String,
    val rating: Double,
    val description: String,
    val imageUrl: String
)
