package com.example.almatyplaces.presentation.list

import androidx.annotation.StringRes

/** State of the "which city am I in" feature. It needs the location runtime permission. */
sealed interface NearMeState {
    data object Idle : NearMeState
    data object Loading : NearMeState
    data class Success(val city: String) : NearMeState

    /** The user denied the permission: the screen explains why it is needed. */
    data object PermissionDenied : NearMeState
    data class Error(@StringRes val messageRes: Int) : NearMeState
}
