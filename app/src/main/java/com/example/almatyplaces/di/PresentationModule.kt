package com.example.almatyplaces.di

import com.example.almatyplaces.presentation.app.AppViewModel
import com.example.almatyplaces.presentation.detail.DetailViewModel
import com.example.almatyplaces.presentation.edit.EditPlaceViewModel
import com.example.almatyplaces.presentation.favorites.FavoritesViewModel
import com.example.almatyplaces.presentation.list.ListViewModel
import com.example.almatyplaces.presentation.login.LoginViewModel
import com.example.almatyplaces.presentation.settings.SettingsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val presentationModule = module {
    viewModel { AppViewModel(get(), get(), get(), get()) }
    viewModel { LoginViewModel(get(), get()) }
    viewModel { ListViewModel(get(), get(), get(), get(), get(), get(), get(), get()) }
    viewModel { params ->
        DetailViewModel(
            placeId = params.get(),
            observePlace = get(),
            observeFavorites = get(),
            toggleFavorite = get(),
            setVisited = get(),
            deletePlace = get()
        )
    }
    viewModel { FavoritesViewModel(get(), get(), get()) }
    viewModel { params ->
        EditPlaceViewModel(
            placeId = params.get(),
            observePlace = get(),
            observePlaces = get(),
            savePlace = get()
        )
    }
    viewModel { SettingsViewModel(get(), get(), get()) }
}
