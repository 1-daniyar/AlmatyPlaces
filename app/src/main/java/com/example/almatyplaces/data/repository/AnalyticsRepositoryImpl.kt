package com.example.almatyplaces.data.repository

import android.os.Bundle
import com.example.almatyplaces.domain.repository.AnalyticsRepository
import com.google.firebase.analytics.FirebaseAnalytics

class AnalyticsRepositoryImpl(private val analytics: FirebaseAnalytics) : AnalyticsRepository {

    override fun logFavoriteAdded(placeId: Int) {
        analytics.logEvent("favorite_added", Bundle().apply {
            putLong("place_id", placeId.toLong())
        })
    }

    override fun logPlaceVisited(placeId: Int) {
        analytics.logEvent("place_visited", Bundle().apply {
            putLong("place_id", placeId.toLong())
        })
    }

    override fun logScreen(name: String) {
        analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, Bundle().apply {
            putString(FirebaseAnalytics.Param.SCREEN_NAME, name)
        })
    }
}