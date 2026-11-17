package com.example.almatyplaces.di

import com.example.almatyplaces.data.remote.PlacesApi
import okhttp3.OkHttpClient
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val networkModule = module {
    single { OkHttpClient.Builder().build() }
    single {
        Retrofit.Builder()
            .baseUrl("https://6ae970c41a7b15aaa510627d.mockapi.io/")
            .client(get())                       // Koin подставит OkHttpClient
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    single { get<Retrofit>().create(PlacesApi::class.java) }
}