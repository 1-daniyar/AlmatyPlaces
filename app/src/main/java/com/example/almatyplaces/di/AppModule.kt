package com.example.almatyplaces.di

/** All Koin modules, in the order they are loaded by [com.example.almatyplaces.MyApp]. */
val appModules = listOf(
    networkModule,
    databaseModule,
    firebaseModule,
    dataModule,
    domainModule,
    presentationModule
)
