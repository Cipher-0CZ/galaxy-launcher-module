package com.galaxyos.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherApps
import android.os.Process
import android.os.UserHandle
import com.galaxyos.launcher.domain.AppEntry
import com.galaxyos.launcher.domain.InstalledApps
import java.text.Collator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.callbackFlow

/**
 * Lists and starts apps through the platform LauncherApps service.
 * Current user only (work profiles are not covered yet).
 */
class LauncherAppsSource(private val context: Context) : InstalledApps {

    private val launcherApps: LauncherApps = context.getSystemService(LauncherApps::class.java)
    private val user: UserHandle = Process.myUserHandle()

    override fun observe(): Flow<List<AppEntry>> = callbackFlow<Unit> {
        val callback = object : LauncherApps.Callback() {
            override fun onPackageRemoved(packageName: String, user: UserHandle) {
                trySend(Unit)
            }

            override fun onPackageAdded(packageName: String, user: UserHandle) {
                trySend(Unit)
            }

            override fun onPackageChanged(packageName: String, user: UserHandle) {
                trySend(Unit)
            }

            override fun onPackagesAvailable(
                packageNames: Array<out String>,
                user: UserHandle,
                replacing: Boolean,
            ) {
                trySend(Unit)
            }

            override fun onPackagesUnavailable(
                packageNames: Array<out String>,
                user: UserHandle,
                replacing: Boolean,
            ) {
                trySend(Unit)
            }
        }
        launcherApps.registerCallback(callback)
        trySend(Unit)
        awaitClose { launcherApps.unregisterCallback(callback) }
    }
        .conflate()
        .map { load() }
        .flowOn(Dispatchers.Default)

    override fun launch(app: AppEntry): Boolean = try {
        launcherApps.startMainActivity(component(app), user, null, null)
        true
    } catch (e: RuntimeException) {
        // ActivityNotFoundException (app removed or disabled) or SecurityException.
        false
    }

    override fun openAppInfo(app: AppEntry): Boolean = try {
        launcherApps.startAppDetailsActivity(component(app), user, null, null)
        true
    } catch (e: RuntimeException) {
        false
    }

    private fun component(app: AppEntry) = ComponentName(app.packageName, app.className)

    private fun load(): List<AppEntry> {
        val collator = Collator.getInstance().apply { strength = Collator.PRIMARY }
        return launcherApps.getActivityList(null, user)
            .filter { it.componentName.packageName != context.packageName }
            .map { info ->
                val cn = info.componentName
                AppEntry(
                    key = cn.flattenToString(),
                    label = info.label?.toString().orEmpty().ifBlank { cn.packageName },
                    packageName = cn.packageName,
                    className = cn.className,
                )
            }
            .sortedWith(compareBy(collator) { it.label })
    }
}
