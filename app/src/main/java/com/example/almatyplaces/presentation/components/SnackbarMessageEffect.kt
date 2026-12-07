package com.example.almatyplaces.presentation.components

import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.res.stringResource

/** Shows [messageRes] in a Snackbar, then tells the ViewModel the message was shown. */
@Composable
fun SnackbarMessageEffect(
    @StringRes messageRes: Int?,
    snackbarHostState: SnackbarHostState,
    onShown: () -> Unit
) {
    val message = messageRes?.let { stringResource(it) }
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            onShown()
        }
    }
}
