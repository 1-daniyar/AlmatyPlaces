package com.example.almatyplaces.domain.usecase

import com.example.almatyplaces.domain.repository.AnalyticsRepository
import com.example.almatyplaces.domain.repository.LocationRepository
import com.example.almatyplaces.domain.util.suspendRunCatching

class GetCurrentCityUseCase(private val repository: LocationRepository) {
    suspend operator fun invoke(): Result<String> = suspendRunCatching { repository.getCurrentCity() }
}

class LogScreenUseCase(private val analytics: AnalyticsRepository) {
    operator fun invoke(screenName: String) = analytics.logScreen(screenName)
}
