package com.poupoinc.app

import android.app.Application
import com.poupoinc.app.di.AppContainer

class PoupOincApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
