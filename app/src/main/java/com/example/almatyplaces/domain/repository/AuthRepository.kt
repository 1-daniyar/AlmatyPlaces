package com.example.almatyplaces.domain.repository

interface AuthRepository {
    val isSignedIn: Boolean

    /** All three suspend functions throw AuthException on failure. */
    suspend fun signIn(email: String, password: String)
    suspend fun signUp(email: String, password: String)
    fun signOut()
}
