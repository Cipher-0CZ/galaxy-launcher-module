package com.galaxyos.launcher.domain

data class LauncherPrefs(
    /** Ordered keys of pinned apps. */
    val pinned: List<String> = emptyList(),
    val hidden: Set<String> = emptySet(),
    val keyboardInSearch: Boolean = true,
    /** Off by default: a typo must never open the wrong app. */
    val launchOnSingleMatch: Boolean = false,
    val showHidden: Boolean = false,
)
