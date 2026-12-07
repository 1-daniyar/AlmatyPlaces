package com.example.almatyplaces.domain.usecase

import com.example.almatyplaces.domain.repository.AuthRepository
import com.example.almatyplaces.domain.repository.PushTokenRepository
import com.example.almatyplaces.domain.util.suspendRunCatching

class IsSignedInUseCase(private val auth: AuthRepository) {
    operator fun invoke(): Boolean = auth.isSignedIn
}

class SignInUseCase(
    private val auth: AuthRepository,
    private val pushTokens: PushTokenRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<Unit> = suspendRunCatching {
        auth.signIn(email.trim(), password)
        // A push token problem must not break signing in.
        suspendRunCatching { pushTokens.syncCurrentToken() }.getOrDefault(Unit)
    }
}

class SignUpUseCase(
    private val auth: AuthRepository,
    private val pushTokens: PushTokenRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<Unit> = suspendRunCatching {
        auth.signUp(email.trim(), password)
        suspendRunCatching { pushTokens.syncCurrentToken() }.getOrDefault(Unit)
    }
}

class SignOutUseCase(private val auth: AuthRepository) {
    operator fun invoke() = auth.signOut()
}

class SyncPushTokenUseCase(private val pushTokens: PushTokenRepository) {
    suspend operator fun invoke(): Result<Unit> = suspendRunCatching { pushTokens.syncCurrentToken() }
}
