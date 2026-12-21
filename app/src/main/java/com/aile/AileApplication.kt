package com.aile

import android.app.Application
import com.aile.di.AppContainer
import com.aile.di.DefaultAppContainer
import android.content.pm.ApplicationInfo
import com.aile.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class AileApplication : Application() {

    lateinit var appContainer: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        appContainer = DefaultAppContainer()
        startKoin {
            androidLogger(resolveLogLevel())
            androidContext(this@AileApplication)
            modules(appModule)
        }
    }

    private fun resolveLogLevel(): Level {
        val isDebuggable = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        return if (isDebuggable) Level.DEBUG else Level.ERROR
    }
}
