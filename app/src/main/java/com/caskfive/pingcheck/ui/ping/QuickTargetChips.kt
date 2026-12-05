package com.caskfive.pingcheck.ui.ping

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * The row under the host field: one chip per host to fill in, then the chip that opens this run's
 * ping settings. A host from the organization carries its icon so the user can tell it apart from
 * their own.
 */
@Composable
fun QuickTargetChips(
    targets: List<FavoriteDisplay>,
    settingsLabel: String,
    settingsSelected: Boolean,
    onTargetClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
) {
    val listState = rememberLazyListState()
    // The row keeps its first visible chip by key, so chips the organization pushes in front of it
    // while the screen is open would start off screen; show the start of the row instead.
    val firstHost = targets.firstOrNull()?.host
    LaunchedEffect(firstHost) {
        listState.scrollToItem(0)
    }

    LazyRow(
        state = listState,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(targets, key = { "${it.source}:${it.host}" }) { target ->
            QuickTargetChip(target, onClick = { onTargetClick(target.host) })
        }
        if (targets.isNotEmpty()) {
            item(key = "settings_divider") {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(24.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant),
                )
            }
        }
        item(key = "settings_chip") {
            FilterChip(
                selected = settingsSelected,
                onClick = onSettingsClick,
                label = { Text(settingsLabel, maxLines = 1) },
                leadingIcon = {
                    Icon(
                        if (settingsSelected) Icons.Default.Check else Icons.Default.Settings,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )
        }
    }
}

@Composable
private fun QuickTargetChip(target: FavoriteDisplay, onClick: () -> Unit) {
    val label = target.displayName ?: target.host
    val fromOrganization = target.source == QuickTargetSource.ORGANIZATION
    AssistChip(
        onClick = onClick,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        modifier = Modifier
            .widthIn(max = 220.dp)
            .then(
                if (fromOrganization) {
                    Modifier.semantics { contentDescription = "$label, from your organization" }
                } else {
                    Modifier
                },
            ),
        leadingIcon = if (fromOrganization) {
            {
                Icon(
                    Icons.Default.Business,
                    contentDescription = null,
                    modifier = Modifier.size(AssistChipDefaults.IconSize),
                )
            }
        } else {
            null
        },
    )
}
