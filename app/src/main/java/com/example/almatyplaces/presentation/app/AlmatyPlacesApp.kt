package com.example.almatyplaces.presentation.app

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.almatyplaces.domain.model.ThemeMode
import com.example.almatyplaces.presentation.navigation.AppNavigation
import com.example.almatyplaces.presentation.theme.AlmatyPlacesTheme
import org.koin.androidx.compose.koinViewModel

/** Root composable: applies the saved theme and shows the navigation. */
@Composable
fun AlmatyPlacesApp(viewModel: AppViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val darkTheme = when (uiState.themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

    AlmatyPlacesTheme(darkTheme = darkTheme) {
        NotificationPermissionEffect()
        AppNavigation(
            startDestination = uiState.startDestination,
            onDestinationChanged = viewModel::onDestinationChanged
        )
    }
}

// Android 13+ needs a runtime permission to show push notifications. Ask once per screen lifetime.
@Composable
private fun NotificationPermissionEffect() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
        var asked by rememberSaveable { mutableStateOf(false) }
        LaunchedEffect(asked) {
            if (!asked) {
                asked = true
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
