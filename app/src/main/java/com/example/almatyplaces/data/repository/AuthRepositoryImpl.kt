package com.example.almatyplaces.data.repository

import com.example.almatyplaces.domain.model.AuthException
import com.example.almatyplaces.domain.model.AuthFailure
import com.example.almatyplaces.domain.repository.AuthRepository
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

class AuthRepositoryImpl(private val auth: FirebaseAuth) : AuthRepository {

    override val isSignedIn: Boolean get() = auth.currentUser != null

    override suspend fun signIn(email: String, password: String) = withAuthErrors {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    override suspend fun signUp(email: String, password: String) = withAuthErrors {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    override fun signOut() = auth.signOut()

    private suspend fun withAuthErrors(block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw AuthException(e.toAuthFailure(), e)
        }
    }

    private fun Exception.toAuthFailure(): AuthFailure = when (this) {
        // The weak password exception is a subclass of the invalid credentials one: keep it first.
        is FirebaseAuthWeakPasswordException -> AuthFailure.WeakPassword
        is FirebaseAuthInvalidCredentialsException,
        is FirebaseAuthInvalidUserException -> AuthFailure.InvalidCredentials
        is FirebaseAuthUserCollisionException -> AuthFailure.EmailInUse
        is FirebaseNetworkException -> AuthFailure.Network
        else -> AuthFailure.Unknown
    }
}
