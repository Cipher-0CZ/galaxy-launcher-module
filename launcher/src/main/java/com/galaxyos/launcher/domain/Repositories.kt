package com.galaxyos.launcher.domain

import kotlinx.coroutines.flow.Flow

interface InstalledApps {
    /** Emits the sorted app list now and again whenever packages change. */
    fun observe(): Flow<List<AppEntry>>

    /** Returns false if the app could not be started. */
    fun launch(app: AppEntry): Boolean

    /** Opens the system app-info screen. Returns false on failure. */
    fun openAppInfo(app: AppEntry): Boolean
}

interface PrefsRepository {
    val prefs: Flow<LauncherPrefs>

    /** Atomic read-modify-write. */
    suspend fun update(transform: (LauncherPrefs) -> LauncherPrefs)
}
