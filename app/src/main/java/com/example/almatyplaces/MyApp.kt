package com.example.almatyplaces

import android.app.Application
import com.example.almatyplaces.di.appModule
import com.example.almatyplaces.di.networkModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@MyApp)
            modules(networkModule, appModule)
        }
    }
}