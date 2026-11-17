package com.example.almatyplaces.di

import com.example.almatyplaces.data.repository.PlacesRepositoryImpl
import com.example.almatyplaces.domain.repository.PlacesRepository
import com.example.almatyplaces.ui.PlacesViewModel
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import presentation.NearMeViewModel

val appModule = module {
    single<PlacesRepository> { PlacesRepositoryImpl(get()) }
    viewModel { PlacesViewModel(get()) }
    viewModel { NearMeViewModel(androidApplication()) }
}