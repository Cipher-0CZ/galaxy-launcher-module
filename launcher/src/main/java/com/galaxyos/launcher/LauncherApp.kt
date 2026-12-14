package com.galaxyos.launcher

import android.app.Application
import com.galaxyos.launcher.di.AppContainer

class LauncherApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
