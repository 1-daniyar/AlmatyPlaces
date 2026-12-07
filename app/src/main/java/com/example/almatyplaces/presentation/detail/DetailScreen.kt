package com.example.almatyplaces.presentation.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.almatyplaces.R
import com.example.almatyplaces.domain.model.Place
import com.example.almatyplaces.presentation.components.AppTopBar
import com.example.almatyplaces.presentation.components.ConfirmDialog
import com.example.almatyplaces.presentation.components.EmptyState
import com.example.almatyplaces.presentation.components.ErrorState
import com.example.almatyplaces.presentation.components.LoadingState
import com.example.almatyplaces.presentation.components.PlaceImage
import com.example.almatyplaces.presentation.components.SnackbarMessageEffect
import com.example.almatyplaces.presentation.preview.previewPlaces
import com.example.almatyplaces.presentation.theme.AlmatyPlacesTheme
import com.example.almatyplaces.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

private const val LONG_DESCRIPTION_LENGTH = 140
private const val COLLAPSED_DESCRIPTION_LINES = 4

/** ROUTE: connects the ViewModel and the screen. The place id comes from navigation. */
@Composable
fun DetailRoute(
    placeId: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    viewModel: DetailViewModel = koinViewModel(parameters = { parametersOf(placeId) })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.isDeleted) { if (uiState.isDeleted) onBack() }
    SnackbarMessageEffect(uiState.messageRes, snackbarHostState, viewModel::onMessageShown)

    DetailScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onFavoriteClick = viewModel::onFavoriteClick,
        onVisitedToggle = viewModel::onVisitedToggle,
        onDeleteConfirmed = viewModel::onDeleteConfirmed,
        onRetry = viewModel::onRetry,
        onEdit = onEdit,
        onBack = onBack
    )
}

/** SCREEN: stateless. Only small UI state (dialog, expanded text) lives here. */
@Composable
fun DetailScreen(
    uiState: DetailUiState,
    snackbarHostState: SnackbarHostState,
    onFavoriteClick: () -> Unit,
    onVisitedToggle: () -> Unit,
    onDeleteConfirmed: () -> Unit,
    onRetry: () -> Unit,
    onEdit: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val place = uiState.place
    val errorRes = uiState.errorRes
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        topBar = {
            AppTopBar(
                title = place?.name ?: stringResource(R.string.detail_default_title),
                onBack = onBack,
                actions = {
                    if (place?.isCustom == true) {
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Default.Edit, stringResource(R.string.action_edit))
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, stringResource(R.string.action_delete))
                        }
                    }
                }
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
            place == null -> EmptyState(
                title = stringResource(R.string.detail_not_found_title),
                message = stringResource(R.string.detail_not_found_message),
                modifier = Modifier.padding(padding)
            )
            else -> PlaceContent(
                place = place,
                isFavorite = uiState.isFavorite,
                isVisited = uiState.isVisited,
                onFavoriteClick = onFavoriteClick,
                onVisitedToggle = onVisitedToggle,
                modifier = Modifier.padding(padding)
            )
        }
    }

    if (showDeleteDialog && place != null) {
        ConfirmDialog(
            title = stringResource(R.string.detail_delete_title),
            message = stringResource(R.string.detail_delete_message, place.name),
            confirmLabel = stringResource(R.string.action_delete),
            onConfirm = {
                showDeleteDialog = false
                onDeleteConfirmed()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Composable
private fun PlaceContent(
    place: Place,
    isFavorite: Boolean,
    isVisited: Boolean,
    onFavoriteClick: () -> Unit,
    onVisitedToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(Spacing.m)
    ) {
        PlaceImage(
            imageUrl = place.imageUrl,
            contentDescription = stringResource(R.string.place_photo, place.name),
            modifier = Modifier
                .fillMaxWidth()
                .height(Spacing.detailImage)
                .clip(RoundedCornerShape(Spacing.m))
        )
        Spacer(Modifier.height(Spacing.m))
        Text(place.name, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(Spacing.s))
        Text(
            text = stringResource(R.string.place_subtitle, place.category, place.rating),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(Spacing.m))
        Text(
            text = place.description,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = if (expanded) Int.MAX_VALUE else COLLAPSED_DESCRIPTION_LINES,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.animateContentSize()
        )
        if (place.description.length > LONG_DESCRIPTION_LENGTH) {
            TextButton(onClick = { expanded = !expanded }) {
                Text(stringResource(if (expanded) R.string.detail_collapse else R.string.detail_expand))
            }
        }
        Spacer(Modifier.height(Spacing.l))
        Button(
            onClick = onFavoriteClick,
            modifier = Modifier.fillMaxWidth().heightIn(min = Spacing.touchTarget)
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = null
            )
            Spacer(Modifier.width(Spacing.s))
            Text(stringResource(if (isFavorite) R.string.favorite_in else R.string.favorite_add))
        }
        AnimatedVisibility(visible = isFavorite) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = Spacing.m),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(stringResource(R.string.detail_visited), style = MaterialTheme.typography.bodyLarge)
                Switch(checked = isVisited, onCheckedChange = { onVisitedToggle() })
            }
        }
    }
}

private val previewState = DetailUiState(isLoading = false, place = previewPlaces[0], isFavorite = true)

@Composable
private fun DetailPreview(uiState: DetailUiState, darkTheme: Boolean = false) {
    AlmatyPlacesTheme(darkTheme = darkTheme) {
        DetailScreen(
            uiState = uiState,
            snackbarHostState = remember { SnackbarHostState() },
            onFavoriteClick = {},
            onVisitedToggle = {},
            onDeleteConfirmed = {},
            onRetry = {},
            onEdit = {},
            onBack = {}
        )
    }
}

@Preview(name = "Place", showBackground = true)
@Composable
private fun DetailScreenPreview() = DetailPreview(previewState)

@Preview(name = "Custom place dark", showBackground = true)
@Composable
private fun DetailScreenCustomPreview() =
    DetailPreview(previewState.copy(place = previewPlaces[3]), darkTheme = true)

@Preview(name = "Not found", showBackground = true)
@Composable
private fun DetailScreenNotFoundPreview() = DetailPreview(DetailUiState(isLoading = false))
