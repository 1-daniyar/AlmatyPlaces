package com.example.almatyplaces.domain.repository

interface AnalyticsRepository {
    fun logFavoriteAdded(placeId: Int)
    fun logPlaceVisited(placeId: Int)
    fun logScreen(name: String)
}