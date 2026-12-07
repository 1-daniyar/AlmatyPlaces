package com.example.almatyplaces.di

import com.example.almatyplaces.domain.usecase.DeletePlaceUseCase
import com.example.almatyplaces.domain.usecase.FilterPlacesUseCase
import com.example.almatyplaces.domain.usecase.GetCurrentCityUseCase
import com.example.almatyplaces.domain.usecase.IsSignedInUseCase
import com.example.almatyplaces.domain.usecase.LogScreenUseCase
import com.example.almatyplaces.domain.usecase.ObserveFavoritesUseCase
import com.example.almatyplaces.domain.usecase.ObservePlaceUseCase
import com.example.almatyplaces.domain.usecase.ObservePlacesUseCase
import com.example.almatyplaces.domain.usecase.ObserveSettingsUseCase
import com.example.almatyplaces.domain.usecase.RefreshPlacesUseCase
import com.example.almatyplaces.domain.usecase.SavePlaceUseCase
import com.example.almatyplaces.domain.usecase.SetSortByNameUseCase
import com.example.almatyplaces.domain.usecase.SetThemeModeUseCase
import com.example.almatyplaces.domain.usecase.SetVisitedUseCase
import com.example.almatyplaces.domain.usecase.SignInUseCase
import com.example.almatyplaces.domain.usecase.SignOutUseCase
import com.example.almatyplaces.domain.usecase.SignUpUseCase
import com.example.almatyplaces.domain.usecase.SyncPushTokenUseCase
import com.example.almatyplaces.domain.usecase.ToggleFavoriteUseCase
import org.koin.dsl.module

val domainModule = module {
    factory { ObservePlacesUseCase(get()) }
    factory { ObservePlaceUseCase(get()) }
    factory { RefreshPlacesUseCase(get()) }
    factory { SavePlaceUseCase(get()) }
    factory { DeletePlaceUseCase(get(), get()) }
    factory { FilterPlacesUseCase() }
    factory { ObserveFavoritesUseCase(get()) }
    factory { ToggleFavoriteUseCase(get(), get()) }
    factory { SetVisitedUseCase(get(), get()) }
    factory { IsSignedInUseCase(get()) }
    factory { SignInUseCase(get(), get()) }
    factory { SignUpUseCase(get(), get()) }
    factory { SignOutUseCase(get()) }
    factory { SyncPushTokenUseCase(get()) }
    factory { ObserveSettingsUseCase(get()) }
    factory { SetThemeModeUseCase(get()) }
    factory { SetSortByNameUseCase(get()) }
    factory { GetCurrentCityUseCase(get()) }
    factory { LogScreenUseCase(get()) }
}
