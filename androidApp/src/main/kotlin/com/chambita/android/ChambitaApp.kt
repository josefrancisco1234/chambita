package com.chambita.android

import android.app.Application
import com.chambita.shared.di.sharedModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class ChambitaApp : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@ChambitaApp)
            modules(sharedModule)
        }
    }
}
