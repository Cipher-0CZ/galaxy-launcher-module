package com.galaxyos.launcher.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.galaxyos.launcher.R
import com.galaxyos.launcher.data.AppIconLoader
import com.galaxyos.launcher.domain.AppEntry

/** All apps: search first, alphabetical when the query is empty. */
@Composable
fun DrawerScreen(
    state: UiState,
    icons: AppIconLoader,
    onQueryChange: (String) -> Unit,
    onOpenApp: (AppEntry) -> Unit,
    onTogglePin: (AppEntry) -> Unit,
    onHide: (AppEntry) -> Unit,
    onUnhide: (AppEntry) -> Unit,
    onAppInfo: (AppEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val listState = rememberLazyListState()
    val currentOpenApp by rememberUpdatedState(onOpenApp)

    LaunchedEffect(Unit) {
        if (state.prefs.keyboardInSearch) {
            // The field may not be attached on the very first frame; skip quietly if so.
            runCatching { focusRequester.requestFocus() }
        }
    }

    // Get the keyboard out of the way as soon as the person scrolls the list.
    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress) keyboard?.hide()
    }

    // Optional: open the only match. Off by default.
    LaunchedEffect(state.query, state.drawerApps, state.prefs.launchOnSingleMatch) {
        if (state.prefs.launchOnSingleMatch &&
            state.query.trim().length >= 2 &&
            state.drawerApps.size == 1
        ) {
            currentOpenApp(state.drawerApps.first())
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 24.dp),
    ) {
        val count = state.drawerApps.size
        OutlinedTextField(
            value = state.query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .focusRequester(focusRequester),
            singleLine = true,
            placeholder = {
                Text(context.resources.getQuantityString(R.plurals.search_hint, count, count))
            },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Go,
            ),
            keyboardActions = KeyboardActions(
                onGo = { state.drawerApps.firstOrNull()?.let(onOpenApp) },
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                cursorColor = MaterialTheme.colorScheme.primary,
                focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 8.dp),
        ) {
            if (state.drawerApps.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = when {
                            state.loading -> stringResource(R.string.loading_apps)
                            state.query.isNotBlank() -> stringResource(R.string.no_match, state.query.trim())
                            else -> stringResource(R.string.no_apps)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                }
            }
            items(state.drawerApps, key = { it.key }) { app ->
                AppRow(
                    app = app,
                    icons = icons,
                    isPinned = app.key in state.pinnedKeys,
                    isHidden = app.key in state.prefs.hidden,
                    canPinMore = state.canPinMore,
                    onOpen = { onOpenApp(app) },
                    onTogglePin = { onTogglePin(app) },
                    onHide = { onHide(app) },
                    onUnhide = { onUnhide(app) },
                    onAppInfo = { onAppInfo(app) },
                )
            }
        }
    }
}
