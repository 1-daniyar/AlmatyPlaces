package com.example.almatyplaces.presentation.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.almatyplaces.R
import com.example.almatyplaces.presentation.components.AppTopBar
import com.example.almatyplaces.presentation.components.CategoryChip
import com.example.almatyplaces.presentation.components.EmptyState
import com.example.almatyplaces.presentation.components.FormTextField
import com.example.almatyplaces.presentation.components.LoadingState
import com.example.almatyplaces.presentation.components.SnackbarMessageEffect
import com.example.almatyplaces.presentation.theme.AlmatyPlacesTheme
import com.example.almatyplaces.presentation.theme.Spacing
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

/** ROUTE: connects the ViewModel and the form. Closes itself after a successful save. */
@Composable
fun EditPlaceRoute(
    placeId: Int,
    onDone: () -> Unit,
    onBack: () -> Unit,
    viewModel: EditPlaceViewModel = koinViewModel(parameters = { parametersOf(placeId) })
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.isSaved) { if (uiState.isSaved) onDone() }
    SnackbarMessageEffect(uiState.messageRes, snackbarHostState, viewModel::onMessageShown)

    EditPlaceScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onFormEdited = viewModel::onFormEdited,
        onSave = viewModel::onSave,
        onBack = onBack
    )
}

/** SCREEN: stateless. The text of the fields is small UI state kept with rememberSaveable. */
@Composable
fun EditPlaceScreen(
    uiState: EditPlaceUiState,
    snackbarHostState: SnackbarHostState,
    onFormEdited: () -> Unit,
    onSave: (PlaceForm) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val title = stringResource(if (uiState.isNew) R.string.edit_title_new else R.string.edit_title_edit)

    Scaffold(
        modifier = modifier,
        topBar = { AppTopBar(title = title, onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when {
            uiState.isLoading -> LoadingState(Modifier.padding(padding))
            uiState.notFound -> EmptyState(
                title = stringResource(R.string.detail_not_found_title),
                message = stringResource(R.string.detail_not_found_message),
                modifier = Modifier.padding(padding)
            )
            else -> PlaceFormContent(
                uiState = uiState,
                onFormEdited = onFormEdited,
                onSave = onSave,
                modifier = Modifier.padding(padding)
            )
        }
    }
}

@Composable
private fun PlaceFormContent(
    uiState: EditPlaceUiState,
    onFormEdited: () -> Unit,
    onSave: (PlaceForm) -> Unit,
    modifier: Modifier = Modifier
) {
    val initial = uiState.initialForm
    var name by rememberSaveable(initial) { mutableStateOf(initial.name) }
    var category by rememberSaveable(initial) { mutableStateOf(initial.category) }
    var rating by rememberSaveable(initial) { mutableStateOf(initial.rating) }
    var description by rememberSaveable(initial) { mutableStateOf(initial.description) }
    var imageUrl by rememberSaveable(initial) { mutableStateOf(initial.imageUrl) }
    val enabled = !uiState.isSaving

    Column(
        modifier = modifier
            .fillMaxWidth()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.m),
        verticalArrangement = Arrangement.spacedBy(Spacing.s)
    ) {
        FormTextField(
            value = name,
            onValueChange = { name = it; onFormEdited() },
            label = stringResource(R.string.edit_field_name),
            error = uiState.nameErrorRes?.let { stringResource(it) },
            enabled = enabled
        )
        FormTextField(
            value = category,
            onValueChange = { category = it; onFormEdited() },
            label = stringResource(R.string.edit_field_category),
            error = uiState.categoryErrorRes?.let { stringResource(it) },
            enabled = enabled
        )
        if (uiState.categorySuggestions.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                items(uiState.categorySuggestions, key = { it }) { suggestion ->
                    CategoryChip(
                        label = suggestion,
                        selected = suggestion == category,
                        onClick = { category = suggestion; onFormEdited() }
                    )
                }
            }
        }
        FormTextField(
            value = rating,
            onValueChange = { rating = it; onFormEdited() },
            label = stringResource(R.string.edit_field_rating),
            error = uiState.ratingErrorRes?.let { stringResource(it) },
            enabled = enabled,
            keyboardType = KeyboardType.Decimal
        )
        FormTextField(
            value = description,
            onValueChange = { description = it },
            label = stringResource(R.string.edit_field_description),
            enabled = enabled,
            singleLine = false,
            minLines = 3,
            imeAction = ImeAction.Default
        )
        FormTextField(
            value = imageUrl,
            onValueChange = { imageUrl = it },
            label = stringResource(R.string.edit_field_image),
            enabled = enabled,
            keyboardType = KeyboardType.Uri,
            imeAction = ImeAction.Done
        )
        Button(
            onClick = { onSave(PlaceForm(name, category, rating, description, imageUrl)) },
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Spacing.touchTarget)
        ) {
            if (uiState.isSaving) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.action_save))
            }
        }
    }
}

@Composable
private fun EditPreview(uiState: EditPlaceUiState, darkTheme: Boolean = false) {
    AlmatyPlacesTheme(darkTheme = darkTheme) {
        EditPlaceScreen(
            uiState = uiState,
            snackbarHostState = remember { SnackbarHostState() },
            onFormEdited = {},
            onSave = {},
            onBack = {}
        )
    }
}

@Preview(name = "New place", showBackground = true)
@Composable
private fun EditPlaceNewPreview() = EditPreview(
    EditPlaceUiState(categorySuggestions = listOf("Кафе", "Парки"))
)

@Preview(name = "Errors dark", showBackground = true)
@Composable
private fun EditPlaceErrorsPreview() = EditPreview(
    EditPlaceUiState(nameErrorRes = R.string.error_name_required, ratingErrorRes = R.string.error_rating_range),
    darkTheme = true
)
