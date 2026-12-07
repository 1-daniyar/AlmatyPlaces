package com.example.almatyplaces.presentation.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.almatyplaces.R
import com.example.almatyplaces.domain.model.Place
import com.example.almatyplaces.presentation.components.AppTopBar
import com.example.almatyplaces.presentation.components.EmptyState
import com.example.almatyplaces.presentation.components.ErrorState
import com.example.almatyplaces.presentation.components.ItemCard
import com.example.almatyplaces.presentation.components.LoadingState
import com.example.almatyplaces.presentation.components.SnackbarMessageEffect
import com.example.almatyplaces.presentation.preview.previewPlaces
import com.example.almatyplaces.presentation.theme.AlmatyPlacesTheme
import com.example.almatyplaces.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel

/** ROUTE: connects the ViewModel and the screen. */
@Composable
fun FavoritesRoute(
    onPlaceClick: (Int) -> Unit,
    onBack: () -> Unit,
    viewModel: FavoritesViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    SnackbarMessageEffect(uiState.messageRes, snackbarHostState, viewModel::onMessageShown)

    FavoritesScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onPlaceClick = onPlaceClick,
        onRemoveFavorite = viewModel::onRemoveFavorite,
        onRetry = viewModel::onRetry,
        onBack = onBack
    )
}

/** SCREEN: stateless, only draws the loading, error, empty or content state. */
@Composable
fun FavoritesScreen(
    uiState: FavoritesUiState,
    snackbarHostState: SnackbarHostState,
    onPlaceClick: (Int) -> Unit,
    onRemoveFavorite: (Place) -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val errorRes = uiState.errorRes

    Scaffold(
        modifier = modifier,
        topBar = { AppTopBar(title = stringResource(R.string.favorites_title), onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when {
            uiState.isLoading -> LoadingState(Modifier.padding(padding))
            errorRes != null -> ErrorState(
                message = stringResource(errorRes),
                onRetry = onRetry,
                modifier = Modifier.padding(padding)
            )
            uiState.items.isEmpty() -> EmptyState(
                title = stringResource(R.string.favorites_empty_title),
                message = stringResource(R.string.favorites_empty_message),
                modifier = Modifier.padding(padding),
                icon = Icons.Default.FavoriteBorder
            )
            else -> LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(Spacing.m),
                verticalArrangement = Arrangement.spacedBy(Spacing.s)
            ) {
                items(uiState.items, key = { it.place.id }) { item ->
                    ItemCard(
                        place = item.place,
                        isFavorite = true,
                        isVisited = item.isVisited,
                        onClick = { onPlaceClick(item.place.id) },
                        onFavoriteClick = { onRemoveFavorite(item.place) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoritesPreview(uiState: FavoritesUiState, darkTheme: Boolean = false) {
    AlmatyPlacesTheme(darkTheme = darkTheme) {
        FavoritesScreen(
            uiState = uiState,
            snackbarHostState = remember { SnackbarHostState() },
            onPlaceClick = {},
            onRemoveFavorite = {},
            onRetry = {},
            onBack = {}
        )
    }
}

@Preview(name = "With favorites", showBackground = true)
@Composable
private fun FavoritesScreenPreview() = FavoritesPreview(
    FavoritesUiState(
        isLoading = false,
        items = listOf(FavoriteItem(previewPlaces[0], isVisited = true), FavoriteItem(previewPlaces[1], false))
    ),
    darkTheme = true
)

@Preview(name = "Empty", showBackground = true)
@Composable
private fun FavoritesScreenEmptyPreview() = FavoritesPreview(FavoritesUiState(isLoading = false))

@Preview(name = "Error", showBackground = true)
@Composable
private fun FavoritesScreenErrorPreview() =
    FavoritesPreview(FavoritesUiState(isLoading = false, errorRes = R.string.error_favorites_load))
