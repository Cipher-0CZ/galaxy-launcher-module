package com.galaxyos.launcher.ui

import android.text.format.DateFormat
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.galaxyos.launcher.R
import com.galaxyos.launcher.data.AppIconLoader
import com.galaxyos.launcher.domain.AppEntry
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

/**
 * Home: a quiet clock at the top, pinned apps anchored at the bottom where a thumb reaches,
 * and one clearly labelled button for All apps. Swiping up also opens All apps, but the
 * button means the gesture is never the only way in.
 */
@Composable
fun HomeScreen(
    state: UiState,
    icons: AppIconLoader,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenApp: (AppEntry) -> Unit,
    onTogglePin: (AppEntry) -> Unit,
    onHide: (AppEntry) -> Unit,
    onUnhide: (AppEntry) -> Unit,
    onAppInfo: (AppEntry) -> Unit,
    onSetDefaultHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val currentOpenDrawer by rememberUpdatedState(onOpenDrawer)

    Column(
        modifier = modifier
            .fillMaxSize()
            // Observes drags without consuming them, so the pinned list still scrolls normally.
            .pointerInput(listState) {
                val threshold = 96.dp.toPx()
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    var total = 0f
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        total += change.positionChange().y
                        if (total < -threshold) {
                            // If the list can still scroll up, this swipe belongs to the list.
                            if (!listState.canScrollForward) currentOpenDrawer()
                            break
                        }
                    }
                }
            }
            .safeDrawingPadding()
            .padding(horizontal = 24.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onOpenSettings, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(
                    text = stringResource(R.string.action_settings),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Clock(Modifier.padding(top = 16.dp))

        if (!state.isDefaultHome) {
            Surface(
                onClick = onSetDefaultHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
                    .heightIn(min = 56.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(
                        text = stringResource(R.string.home_set_default),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = stringResource(R.string.home_set_default_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.Bottom,
        ) {
            if (state.pinned.isEmpty() && !state.loading) {
                item(key = "empty") {
                    Text(
                        text = stringResource(R.string.pinned_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 16.dp),
                    )
                }
            }
            items(state.pinned, key = { it.key }) { app ->
                AppRow(
                    app = app,
                    icons = icons,
                    isPinned = true,
                    isHidden = false,
                    canPinMore = true,
                    onOpen = { onOpenApp(app) },
                    onTogglePin = { onTogglePin(app) },
                    onHide = { onHide(app) },
                    onUnhide = { onUnhide(app) },
                    onAppInfo = { onAppInfo(app) },
                )
            }
        }

        OutlinedButton(
            onClick = onOpenDrawer,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 16.dp)
                .heightIn(min = 56.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        ) {
            Text(
                text = stringResource(R.string.action_all_apps),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun Clock(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val locale = Locale.getDefault()
    val is24Hour = DateFormat.is24HourFormat(context)
    val timeFormatter = remember(is24Hour, locale) {
        DateTimeFormatter.ofPattern(if (is24Hour) "HH:mm" else "h:mm a", locale)
    }
    val dateFormatter = remember(locale) {
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "EEEEdMMMM"), locale)
    }

    var now by remember { mutableStateOf(LocalDateTime.now()) }
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        // Ticks once a minute, only while the screen is visible.
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                val t = LocalDateTime.now()
                now = t
                delay(60_000L - (t.second * 1_000L + t.nano / 1_000_000L))
            }
        }
    }

    Column(modifier) {
        Text(
            text = now.format(timeFormatter),
            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Light),
        )
        Text(
            text = now.format(dateFormatter),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
