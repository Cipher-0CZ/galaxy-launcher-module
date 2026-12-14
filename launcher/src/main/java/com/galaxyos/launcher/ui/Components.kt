package com.galaxyos.launcher.ui

import android.graphics.Bitmap
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.galaxyos.launcher.R
import com.galaxyos.launcher.data.AppIconLoader
import com.galaxyos.launcher.domain.AppEntry
import com.galaxyos.launcher.domain.Pinning

/** Small monospace tag. Monospace is reserved for labels, as in the design tokens. */
@Composable
fun MonoTag(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
    )
}

@Composable
fun AppIcon(
    app: AppEntry,
    icons: AppIconLoader,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
) {
    val sizePx = with(LocalDensity.current) { size.roundToPx() }
    val bitmap by produceState<Bitmap?>(icons.cached(app, sizePx), app.key, sizePx) {
        if (value == null) value = icons.load(app, sizePx)
    }
    val image = remember(bitmap) { bitmap?.asImageBitmap() }
    Box(modifier.size(size)) {
        if (image != null) {
            // Decorative: the row's label already names the app.
            Image(bitmap = image, contentDescription = null, modifier = Modifier.fillMaxSize())
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppRow(
    app: AppEntry,
    icons: AppIconLoader,
    isPinned: Boolean,
    isHidden: Boolean,
    canPinMore: Boolean,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit,
    onHide: () -> Unit,
    onUnhide: () -> Unit,
    onAppInfo: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuOpen by remember { mutableStateOf(false) }

    Box(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .combinedClickable(
                    onClickLabel = stringResource(R.string.a11y_open, app.label),
                    onClick = onOpen,
                    onLongClickLabel = stringResource(R.string.a11y_options, app.label),
                    onLongClick = { menuOpen = true },
                )
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppIcon(app, icons)
            Text(
                text = app.label,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (isPinned) MonoTag(stringResource(R.string.tag_pinned))
            if (isHidden) MonoTag(stringResource(R.string.tag_hidden))
        }

        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
            DropdownMenuItem(
                text = {
                    Text(
                        when {
                            isPinned -> stringResource(R.string.menu_unpin)
                            canPinMore -> stringResource(R.string.menu_pin)
                            else -> stringResource(R.string.menu_pin_full, Pinning.MAX_PINNED)
                        },
                    )
                },
                enabled = isPinned || canPinMore,
                onClick = {
                    menuOpen = false
                    onTogglePin()
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(if (isHidden) R.string.menu_unhide else R.string.menu_hide)) },
                onClick = {
                    menuOpen = false
                    if (isHidden) onUnhide() else onHide()
                },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.menu_app_info)) },
                onClick = {
                    menuOpen = false
                    onAppInfo()
                },
            )
        }
    }
}
