package com.galaxyos.launcher.di

import android.content.Context
import com.galaxyos.launcher.data.AppIconLoader
import com.galaxyos.launcher.data.DataStorePrefsRepository
import com.galaxyos.launcher.data.LauncherAppsSource
import com.galaxyos.launcher.domain.InstalledApps
import com.galaxyos.launcher.domain.PrefsRepository
import com.galaxyos.launcher.platform.HomeRole

/** Small hand-written container, as in the main app (no DI framework yet). */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val installedApps: InstalledApps = LauncherAppsSource(appContext)
    val prefs: PrefsRepository = DataStorePrefsRepository(appContext)
    val icons = AppIconLoader(appContext)
    val homeRole = HomeRole(appContext)
}
