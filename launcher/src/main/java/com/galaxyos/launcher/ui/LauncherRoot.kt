package com.galaxyos.launcher.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.galaxyos.launcher.R
import com.galaxyos.launcher.data.AppIconLoader
import com.galaxyos.launcher.domain.AppEntry

@Composable
fun LauncherRoot(
    state: UiState,
    icons: AppIconLoader,
    viewModel: LauncherViewModel,
    onSetDefaultHome: () -> Unit,
) {
    val context = LocalContext.current
    fun toast(@StringRes message: Int) =
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()

    val openApp: (AppEntry) -> Unit = { app ->
        if (!viewModel.open(app)) toast(R.string.toast_cannot_open)
    }
    val openInfo: (AppEntry) -> Unit = { app ->
        if (!viewModel.openAppInfo(app)) toast(R.string.toast_cannot_open)
    }
    val hideApp: (AppEntry) -> Unit = { app ->
        viewModel.hide(app)
        // Hiding must never feel like deleting: say how to get the app back.
        if (!state.prefs.showHidden) toast(R.string.toast_hidden)
    }

    // Back from All apps or Settings returns Home. Back on Home does nothing, as on any launcher.
    BackHandler(enabled = state.screen != LauncherScreen.HOME, onBack = viewModel::goHome)

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Crossfade(targetState = state.screen, label = "screen") { screen ->
            when (screen) {
                LauncherScreen.HOME -> HomeScreen(
                    state = state,
                    icons = icons,
                    onOpenDrawer = viewModel::openDrawer,
                    onOpenSettings = viewModel::openSettings,
                    onOpenApp = openApp,
                    onTogglePin = viewModel::togglePin,
                    onHide = hideApp,
                    onUnhide = viewModel::unhide,
                    onAppInfo = openInfo,
                    onSetDefaultHome = onSetDefaultHome,
                )

                LauncherScreen.DRAWER -> DrawerScreen(
                    state = state,
                    icons = icons,
                    onQueryChange = viewModel::onQueryChange,
                    onOpenApp = openApp,
                    onTogglePin = viewModel::togglePin,
                    onHide = hideApp,
                    onUnhide = viewModel::unhide,
                    onAppInfo = openInfo,
                )

                LauncherScreen.SETTINGS -> SettingsScreen(
                    state = state,
                    onBack = viewModel::goHome,
                    onKeyboardInSearch = viewModel::setKeyboardInSearch,
                    onLaunchOnSingleMatch = viewModel::setLaunchOnSingleMatch,
                    onShowHidden = viewModel::setShowHidden,
                    onChangeDefaultHome = onSetDefaultHome,
                )
            }
        }
    }
}
