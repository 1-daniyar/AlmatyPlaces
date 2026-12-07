package com.example.almatyplaces.presentation.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.almatyplaces.R
import com.example.almatyplaces.presentation.components.AppTopBar
import com.example.almatyplaces.presentation.components.FormTextField
import com.example.almatyplaces.presentation.components.SnackbarMessageEffect
import com.example.almatyplaces.presentation.theme.AlmatyPlacesTheme
import com.example.almatyplaces.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel

/** ROUTE: connects the ViewModel and the screen. */
@Composable
fun LoginRoute(
    onSignedIn: () -> Unit,
    viewModel: LoginViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.isSignedIn) { if (uiState.isSignedIn) onSignedIn() }
    SnackbarMessageEffect(uiState.messageRes, snackbarHostState, viewModel::onMessageShown)

    LoginScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onFormEdited = viewModel::onFormEdited,
        onSignIn = viewModel::onSignInClick,
        onSignUp = viewModel::onSignUpClick
    )
}

/** SCREEN: stateless. Typed email and password are small UI state, kept over rotation. */
@Composable
fun LoginScreen(
    uiState: LoginUiState,
    snackbarHostState: SnackbarHostState,
    onFormEdited: () -> Unit,
    onSignIn: (email: String, password: String) -> Unit,
    onSignUp: (email: String, password: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val enabled = !uiState.isLoading

    Scaffold(
        modifier = modifier,
        topBar = { AppTopBar(title = stringResource(R.string.login_title)) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(Spacing.l),
            verticalArrangement = Arrangement.spacedBy(Spacing.s, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.login_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            FormTextField(
                value = email,
                onValueChange = { email = it; onFormEdited() },
                label = stringResource(R.string.login_email),
                error = uiState.emailErrorRes?.let { stringResource(it) },
                enabled = enabled,
                keyboardType = KeyboardType.Email
            )
            FormTextField(
                value = password,
                onValueChange = { password = it; onFormEdited() },
                label = stringResource(R.string.login_password),
                error = uiState.passwordErrorRes?.let { stringResource(it) },
                enabled = enabled,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                keyboardActions = KeyboardActions(onDone = { onSignIn(email, password) }),
                visualTransformation = PasswordVisualTransformation()
            )
            Button(
                onClick = { onSignIn(email, password) },
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Spacing.touchTarget)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.login_sign_in))
                }
            }
            OutlinedButton(
                onClick = { onSignUp(email, password) },
                enabled = enabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Spacing.touchTarget)
            ) { Text(stringResource(R.string.login_sign_up)) }
        }
    }
}

@Preview(name = "Login", showBackground = true)
@Composable
private fun LoginScreenPreview() {
    AlmatyPlacesTheme {
        LoginScreen(LoginUiState(), remember { SnackbarHostState() }, {}, { _, _ -> }, { _, _ -> })
    }
}

@Preview(name = "Login errors dark", showBackground = true)
@Composable
private fun LoginScreenErrorPreview() {
    AlmatyPlacesTheme(darkTheme = true) {
        LoginScreen(
            LoginUiState(emailErrorRes = R.string.error_email_invalid, passwordErrorRes = R.string.error_password_short),
            remember { SnackbarHostState() }, {}, { _, _ -> }, { _, _ -> }
        )
    }
}
