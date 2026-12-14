package com.galaxyos.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.graphics.Bitmap
import android.os.Process
import android.util.LruCache
import androidx.core.graphics.drawable.toBitmap
import com.galaxyos.launcher.domain.AppEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Loads badged launcher icons off the main thread and keeps a small in-memory cache. */
class AppIconLoader(context: Context) {

    private val launcherApps: LauncherApps = context.getSystemService(LauncherApps::class.java)
    private val user = Process.myUserHandle()
    private val cache = LruCache<String, Bitmap>(CACHE_ENTRIES)

    fun cached(app: AppEntry, sizePx: Int): Bitmap? = cache.get(cacheKey(app, sizePx))

    suspend fun load(app: AppEntry, sizePx: Int): Bitmap? {
        cached(app, sizePx)?.let { return it }
        return withContext(Dispatchers.Default) {
            try {
                val intent = Intent(Intent.ACTION_MAIN)
                    .addCategory(Intent.CATEGORY_LAUNCHER)
                    .setComponent(ComponentName(app.packageName, app.className))
                val info = launcherApps.resolveActivity(intent, user)
                    ?: return@withContext null
                val bitmap = info.getBadgedIcon(0).toBitmap(sizePx, sizePx)
                cache.put(cacheKey(app, sizePx), bitmap)
                bitmap
            } catch (e: RuntimeException) {
                null // App changed or was removed while loading; the row just shows no icon.
            }
        }
    }

    private fun cacheKey(app: AppEntry, sizePx: Int) = "${app.key}@$sizePx"

    private companion object {
        const val CACHE_ENTRIES = 200
    }
}
