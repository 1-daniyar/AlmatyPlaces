package com.example.almatyplaces.presentation.login

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.almatyplaces.R
import com.example.almatyplaces.domain.model.AuthException
import com.example.almatyplaces.domain.model.AuthFailure
import com.example.almatyplaces.domain.usecase.SignInUseCase
import com.example.almatyplaces.domain.usecase.SignUpUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val MIN_PASSWORD_LENGTH = 6
private val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

data class LoginUiState(
    val isLoading: Boolean = false,
    val isSignedIn: Boolean = false,
    @StringRes val emailErrorRes: Int? = null,
    @StringRes val passwordErrorRes: Int? = null,
    @StringRes val messageRes: Int? = null
)

class LoginViewModel(
    private val signIn: SignInUseCase,
    private val signUp: SignUpUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onSignInClick(email: String, password: String) =
        submit(email, password) { e, p -> signIn(e, p) }

    fun onSignUpClick(email: String, password: String) =
        submit(email, password) { e, p -> signUp(e, p) }

    /** Clears the field errors as soon as the user edits a field. */
    fun onFormEdited() {
        val state = _uiState.value
        if (state.emailErrorRes != null || state.passwordErrorRes != null) {
            _uiState.update { it.copy(emailErrorRes = null, passwordErrorRes = null) }
        }
    }

    fun onMessageShown() = _uiState.update { it.copy(messageRes = null) }

    private fun submit(
        email: String,
        password: String,
        action: suspend (String, String) -> Result<Unit>
    ) {
        if (_uiState.value.isLoading) return
        val trimmedEmail = email.trim()
        val emailError = when {
            trimmedEmail.isEmpty() -> R.string.error_email_required
            !EMAIL_REGEX.matches(trimmedEmail) -> R.string.error_email_invalid
            else -> null
        }
        val passwordError = if (password.length < MIN_PASSWORD_LENGTH) R.string.error_password_short else null
        if (emailError != null || passwordError != null) {
            _uiState.update { it.copy(emailErrorRes = emailError, passwordErrorRes = passwordError) }
            return
        }

        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            action(trimmedEmail, password).fold(
                onSuccess = { _uiState.update { it.copy(isLoading = false, isSignedIn = true) } },
                onFailure = { error ->
                    _uiState.update { it.copy(isLoading = false, messageRes = error.toMessageRes()) }
                }
            )
        }
    }

    private fun Throwable.toMessageRes(): Int =
        when ((this as? AuthException)?.failure) {
            AuthFailure.WeakPassword -> R.string.auth_error_weak_password
            AuthFailure.InvalidCredentials -> R.string.auth_error_credentials
            AuthFailure.EmailInUse -> R.string.auth_error_email_in_use
            AuthFailure.Network -> R.string.auth_error_network
            else -> R.string.auth_error_unknown
        }
}
