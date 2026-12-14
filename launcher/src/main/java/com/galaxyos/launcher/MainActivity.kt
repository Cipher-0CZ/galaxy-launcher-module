package com.galaxyos.launcher

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.galaxyos.launcher.ui.GalaxyTheme
import com.galaxyos.launcher.ui.LauncherRoot
import com.galaxyos.launcher.ui.LauncherViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels { LauncherViewModel.Factory }
    private val container get() = (application as LauncherApp).container

    // The Home role dialog (Android 10+) must be started for a result.
    private val homeRequest = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.setDefaultHome(container.homeRole.isDefault())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        // Pressing Home while this app is already open returns to the Home screen.
        addOnNewIntentListener { intent ->
            if (intent.hasCategory(Intent.CATEGORY_HOME)) viewModel.goHome()
        }

        setContent {
            GalaxyTheme {
                val state by viewModel.state.collectAsStateWithLifecycle()
                LauncherRoot(
                    state = state,
                    icons = container.icons,
                    viewModel = viewModel,
                    onSetDefaultHome = ::requestHomeRole,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.setDefaultHome(container.homeRole.isDefault())
    }

    private fun requestHomeRole() {
        homeRequest.launch(container.homeRole.requestIntent())
    }
}
