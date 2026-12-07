package com.example.almatyplaces.presentation.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.almatyplaces.R
import com.example.almatyplaces.domain.model.AppSettings
import com.example.almatyplaces.domain.model.ThemeMode
import com.example.almatyplaces.presentation.components.AppTopBar
import com.example.almatyplaces.presentation.theme.AlmatyPlacesTheme
import com.example.almatyplaces.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel

/** ROUTE: connects the ViewModel and the screen. */
@Composable
fun SettingsRoute(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SettingsScreen(
        uiState = uiState,
        onThemeSelected = viewModel::onThemeSelected,
        onSortByNameChanged = viewModel::onSortByNameChanged,
        onBack = onBack
    )
}

/** SCREEN: stateless. The settings are saved in DataStore, so they survive an app restart. */
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onThemeSelected: (ThemeMode) -> Unit,
    onSortByNameChanged: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = { AppTopBar(title = stringResource(R.string.settings_title), onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.m)
        ) {
            Text(
                text = stringResource(R.string.settings_theme),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Column(Modifier.selectableGroup()) {
                ThemeOption(R.string.settings_theme_system, ThemeMode.System, uiState.settings.themeMode, onThemeSelected)
                ThemeOption(R.string.settings_theme_light, ThemeMode.Light, uiState.settings.themeMode, onThemeSelected)
                ThemeOption(R.string.settings_theme_dark, ThemeMode.Dark, uiState.settings.themeMode, onThemeSelected)
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = Spacing.s))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Spacing.touchTarget)
                    .toggleable(
                        value = uiState.settings.sortByName,
                        role = Role.Switch,
                        onValueChange = onSortByNameChanged
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.settings_sort_by_name),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f)
                )
                Switch(checked = uiState.settings.sortByName, onCheckedChange = null)
            }
        }
    }
}

@Composable
private fun ThemeOption(
    @StringRes labelRes: Int,
    mode: ThemeMode,
    selectedMode: ThemeMode,
    onSelected: (ThemeMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = Spacing.touchTarget)
            .selectable(selected = mode == selectedMode, role = Role.RadioButton, onClick = { onSelected(mode) }),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = mode == selectedMode, onClick = null)
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = Spacing.m)
        )
    }
}

@Preview(name = "Settings", showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    AlmatyPlacesTheme(darkTheme = true) {
        SettingsScreen(
            uiState = SettingsUiState(AppSettings(themeMode = ThemeMode.Dark, sortByName = true)),
            onThemeSelected = {},
            onSortByNameChanged = {},
            onBack = {}
        )
    }
}
