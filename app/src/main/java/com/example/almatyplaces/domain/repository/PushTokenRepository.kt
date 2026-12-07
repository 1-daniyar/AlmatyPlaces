package com.example.almatyplaces.domain.repository

interface PushTokenRepository {
    suspend fun syncCurrentToken()
    suspend fun saveToken(token: String)
}