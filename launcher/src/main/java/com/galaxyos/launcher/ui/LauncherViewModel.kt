package com.galaxyos.launcher.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.galaxyos.launcher.LauncherApp
import com.galaxyos.launcher.domain.AppEntry
import com.galaxyos.launcher.domain.AppSearch
import com.galaxyos.launcher.domain.InstalledApps
import com.galaxyos.launcher.domain.LauncherPrefs
import com.galaxyos.launcher.domain.Pinning
import com.galaxyos.launcher.domain.PrefsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LauncherScreen { HOME, DRAWER, SETTINGS }

data class UiState(
    val screen: LauncherScreen = LauncherScreen.HOME,
    val loading: Boolean = true,
    val pinned: List<AppEntry> = emptyList(),
    val pinnedKeys: Set<String> = emptySet(),
    val drawerApps: List<AppEntry> = emptyList(),
    val query: String = "",
    val prefs: LauncherPrefs = LauncherPrefs(),
    val hiddenCount: Int = 0,
    /** True until the activity has checked, so the setup hint never flashes. */
    val isDefaultHome: Boolean = true,
) {
    val canPinMore: Boolean get() = pinned.size < Pinning.MAX_PINNED
}

class LauncherViewModel(
    private val installedApps: InstalledApps,
    private val prefsRepository: PrefsRepository,
) : ViewModel() {

    private val screenFlow = MutableStateFlow(LauncherScreen.HOME)
    private val queryFlow = MutableStateFlow("")
    private val defaultHomeFlow = MutableStateFlow(true)

    val state: StateFlow<UiState> = combine(
        installedApps.observe(),
        prefsRepository.prefs,
        screenFlow,
        queryFlow,
        defaultHomeFlow,
    ) { apps, prefs, screen, query, isDefault ->
        val byKey = apps.associateBy { it.key }
        val pinned = prefs.pinned.mapNotNull { byKey[it] }.filter { it.key !in prefs.hidden }
        val selectable = if (prefs.showHidden) apps else apps.filter { it.key !in prefs.hidden }
        UiState(
            screen = screen,
            loading = false,
            pinned = pinned,
            pinnedKeys = pinned.mapTo(HashSet()) { it.key },
            drawerApps = AppSearch.filter(selectable, query),
            query = query,
            prefs = prefs,
            hiddenCount = apps.count { it.key in prefs.hidden },
            isDefaultHome = isDefault,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(60_000), UiState())

    // Navigation
    fun openDrawer() {
        queryFlow.value = ""
        screenFlow.value = LauncherScreen.DRAWER
    }

    fun openSettings() {
        screenFlow.value = LauncherScreen.SETTINGS
    }

    fun goHome() {
        queryFlow.value = ""
        screenFlow.value = LauncherScreen.HOME
    }

    fun onQueryChange(value: String) {
        queryFlow.value = value
    }

    fun setDefaultHome(value: Boolean) {
        defaultHomeFlow.value = value
    }

    // Apps
    /** Starts the app and returns to Home. Returns false if it could not start. */
    fun open(app: AppEntry): Boolean {
        val started = installedApps.launch(app)
        if (started) goHome()
        return started
    }

    fun openAppInfo(app: AppEntry): Boolean = installedApps.openAppInfo(app)

    fun togglePin(app: AppEntry) {
        // Work from the visible list so keys of removed apps never take up a slot.
        val visible = state.value.pinned.map { it.key }
        update { prefs ->
            val next = if (app.key in visible) {
                Pinning.remove(visible, app.key)
            } else {
                Pinning.add(visible, app.key) ?: visible
            }
            prefs.copy(pinned = next)
        }
    }

    fun hide(app: AppEntry) = update {
        it.copy(hidden = it.hidden + app.key, pinned = Pinning.remove(it.pinned, app.key))
    }

    fun unhide(app: AppEntry) = update { it.copy(hidden = it.hidden - app.key) }

    // Settings
    fun setKeyboardInSearch(value: Boolean) = update { it.copy(keyboardInSearch = value) }
    fun setLaunchOnSingleMatch(value: Boolean) = update { it.copy(launchOnSingleMatch = value) }
    fun setShowHidden(value: Boolean) = update { it.copy(showHidden = value) }

    private fun update(transform: (LauncherPrefs) -> LauncherPrefs) {
        viewModelScope.launch { prefsRepository.update(transform) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as LauncherApp
                LauncherViewModel(app.container.installedApps, app.container.prefs)
            }
        }
    }
}
