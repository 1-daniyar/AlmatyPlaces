package com.example.almatyplaces.di

import com.example.almatyplaces.data.repository.AnalyticsRepositoryImpl
import com.example.almatyplaces.data.repository.AuthRepositoryImpl
import com.example.almatyplaces.data.repository.FavoritesRepositoryImpl
import com.example.almatyplaces.data.repository.LocationRepositoryImpl
import com.example.almatyplaces.data.repository.PlacesRepositoryImpl
import com.example.almatyplaces.data.repository.PushTokenRepositoryImpl
import com.example.almatyplaces.data.repository.SettingsRepositoryImpl
import com.example.almatyplaces.domain.repository.AnalyticsRepository
import com.example.almatyplaces.domain.repository.AuthRepository
import com.example.almatyplaces.domain.repository.FavoritesRepository
import com.example.almatyplaces.domain.repository.LocationRepository
import com.example.almatyplaces.domain.repository.PlacesRepository
import com.example.almatyplaces.domain.repository.PushTokenRepository
import com.example.almatyplaces.domain.repository.SettingsRepository
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val dataModule = module {
    single<PlacesRepository> { PlacesRepositoryImpl(api = get(), dao = get()) }
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    single<FavoritesRepository> { FavoritesRepositoryImpl(get(), get()) }
    single<PushTokenRepository> { PushTokenRepositoryImpl(get(), get(), get()) }
    single<AnalyticsRepository> { AnalyticsRepositoryImpl(get()) }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }
    single<LocationRepository> { LocationRepositoryImpl(androidContext()) }
}
