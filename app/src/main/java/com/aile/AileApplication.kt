package com.aile

import android.app.Application
import com.aile.di.AppContainer
import com.aile.di.DefaultAppContainer

class AileApplication : Application() {

    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = DefaultAppContainer()
    }
}
