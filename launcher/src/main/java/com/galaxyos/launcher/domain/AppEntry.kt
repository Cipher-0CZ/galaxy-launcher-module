package com.galaxyos.launcher.domain

/** One launchable activity. [key] is ComponentName.flattenToString(), stable across restarts. */
data class AppEntry(
    val key: String,
    val label: String,
    val packageName: String,
    val className: String,
)
