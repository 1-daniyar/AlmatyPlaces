package com.example.almatyplaces.presentation.list

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.almatyplaces.R
import com.example.almatyplaces.domain.model.Place
import com.example.almatyplaces.presentation.components.AppTopBar
import com.example.almatyplaces.presentation.components.CategoryChip
import com.example.almatyplaces.presentation.components.EmptyState
import com.example.almatyplaces.presentation.components.ErrorState
import com.example.almatyplaces.presentation.components.FormTextField
import com.example.almatyplaces.presentation.components.ItemCard
import com.example.almatyplaces.presentation.components.LoadingState
import com.example.almatyplaces.presentation.components.SnackbarMessageEffect
import com.example.almatyplaces.presentation.preview.previewContentState
import com.example.almatyplaces.presentation.preview.previewEmptyState
import com.example.almatyplaces.presentation.preview.previewErrorState
import com.example.almatyplaces.presentation.preview.previewLoadingState
import com.example.almatyplaces.presentation.theme.AlmatyPlacesTheme
import com.example.almatyplaces.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel

/** ROUTE: the only place that knows the ViewModel and the Android permission launcher. */
@Composable
fun ListRoute(
    onPlaceClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAddClick: () -> Unit,
    onSignedOut: () -> Unit,
    viewModel: ListViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.onLocationPermissionGranted() else viewModel.onLocationPermissionDenied()
    }

    SnackbarMessageEffect(uiState.messageRes, snackbarHostState, viewModel::onMessageShown)

    ListScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onSearchChange = viewModel::onSearchChange,
        onCategorySelected = viewModel::onCategorySelected,
        onFavoriteClick = viewModel::onFavoriteClick,
        onRetry = viewModel::onRetry,
        onPlaceClick = onPlaceClick,
        onFavoritesClick = onFavoritesClick,
        onSettingsClick = onSettingsClick,
        onAddClick = onAddClick,
        onSignOutClick = {
            viewModel.onSignOutClick()
            onSignedOut()
        },
        onRequestLocation = {
            locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        },
        onOpenAppSettings = {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(Uri.fromParts("package", context.packageName, null))
            )
        }
    )
}

/** SCREEN: stateless. It gets the state and lambdas and knows nothing about the ViewModel. */
@Composable
fun ListScreen(
    uiState: ListUiState,
    snackbarHostState: SnackbarHostState,
    onSearchChange: (String) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onFavoriteClick: (Place) -> Unit,
    onRetry: () -> Unit,
    onPlaceClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAddClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onRequestLocation: () -> Unit,
    onOpenAppSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val errorRes = uiState.errorRes

    Scaffold(
        modifier = modifier,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.list_title, uiState.places.size),
                actions = {
                    IconButton(onClick = onFavoritesClick) {
                        Icon(Icons.Default.Favorite, stringResource(R.string.action_open_favorites))
                    }
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Default.Settings, stringResource(R.string.settings_title))
                    }
                    IconButton(onClick = onSignOutClick) {
                        Icon(Icons.AutoMirrored.Filled.Logout, stringResource(R.string.action_sign_out))
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddClick,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.action_add_place)) }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when {
            uiState.isLoading -> LoadingState(Modifier.padding(padding))
            errorRes != null -> ErrorState(
                message = stringResource(errorRes),
                onRetry = onRetry,
                modifier = Modifier.padding(padding)
            )
            else -> PlacesList(
                uiState = uiState,
                onSearchChange = onSearchChange,
                onCategorySelected = onCategorySelected,
                onFavoriteClick = onFavoriteClick,
                onRetry = onRetry,
                onPlaceClick = onPlaceClick,
                onRequestLocation = onRequestLocation,
                onOpenAppSettings = onOpenAppSettings,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

// One scrolling list: the header scrolls away, so landscape keeps enough room for the places.
@Composable
private fun PlacesList(
    uiState: ListUiState,
    onSearchChange: (String) -> Unit,
    onCategorySelected: (String?) -> Unit,
    onFavoriteClick: (Place) -> Unit,
    onRetry: () -> Unit,
    onPlaceClick: (Int) -> Unit,
    onRequestLocation: () -> Unit,
    onOpenAppSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Spacing.m, end = Spacing.m, top = Spacing.s, bottom = Spacing.fabClearance
        ),
        verticalArrangement = Arrangement.spacedBy(Spacing.s)
    ) {
        item(key = "near_me") {
            NearMeBanner(
                state = uiState.nearMe,
                onRequestLocation = onRequestLocation,
                onOpenAppSettings = onOpenAppSettings
            )
        }
        if (uiState.isShowingCache) {
            item(key = "cached_notice") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.list_cached_notice),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
                }
            }
        }
        item(key = "categories") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                item(key = "all") {
                    CategoryChip(
                        label = stringResource(R.string.list_category_all),
                        selected = uiState.selectedCategory == null,
                        onClick = { onCategorySelected(null) }
                    )
                }
                items(uiState.categories, key = { it }) { category ->
                    CategoryChip(
                        label = category,
                        selected = category == uiState.selectedCategory,
                        onClick = { onCategorySelected(category) }
                    )
                }
            }
        }
        item(key = "search") {
            FormTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                label = stringResource(R.string.list_search_label),
                imeAction = ImeAction.Search
            )
        }
        if (uiState.places.isEmpty()) {
            item(key = "empty") {
                EmptyState(
                    title = stringResource(R.string.list_empty_title),
                    message = stringResource(R.string.list_empty_message),
                    modifier = Modifier.padding(vertical = Spacing.xl)
                )
            }
        } else {
            items(uiState.places, key = { it.id }) { place ->
                ItemCard(
                    place = place,
                    isFavorite = place.id in uiState.favoriteIds,
                    onClick = { onPlaceClick(place.id) },
                    onFavoriteClick = { onFavoriteClick(place) },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

// ---------- Previews: one per state, no ViewModel needed ----------

@Composable
private fun ListScreenForPreview(uiState: ListUiState, darkTheme: Boolean = false) {
    AlmatyPlacesTheme(darkTheme = darkTheme) {
        ListScreen(
            uiState = uiState,
            snackbarHostState = remember { SnackbarHostState() },
            onSearchChange = {},
            onCategorySelected = {},
            onFavoriteClick = {},
            onRetry = {},
            onPlaceClick = {},
            onFavoritesClick = {},
            onSettingsClick = {},
            onAddClick = {},
            onSignOutClick = {},
            onRequestLocation = {},
            onOpenAppSettings = {}
        )
    }
}

@Preview(name = "Loading", showBackground = true)
@Composable
private fun ListScreenLoadingPreview() = ListScreenForPreview(previewLoadingState)

@Preview(name = "Content", showBackground = true)
@Composable
private fun ListScreenContentPreview() = ListScreenForPreview(previewContentState)

@Preview(name = "Content dark", showBackground = true)
@Composable
private fun ListScreenDarkPreview() = ListScreenForPreview(previewContentState, darkTheme = true)

@Preview(name = "Empty", showBackground = true)
@Composable
private fun ListScreenEmptyPreview() = ListScreenForPreview(previewEmptyState)

@Preview(name = "Error", showBackground = true)
@Composable
private fun ListScreenErrorPreview() = ListScreenForPreview(previewErrorState)
