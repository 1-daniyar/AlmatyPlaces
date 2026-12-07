package com.example.almatyplaces.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "places")
data class PlaceEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val category: String,
    val rating: Double,
    val description: String,
    val imageUrl: String,
    val isCustom: Boolean
)
