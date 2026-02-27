package com.nhapp.app

import android.app.Application
import com.nhapp.app.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class NHApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@NHApp)
            modules(appModule)
        }
    }
}
