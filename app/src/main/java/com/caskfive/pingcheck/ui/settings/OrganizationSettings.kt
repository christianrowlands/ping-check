package com.caskfive.pingcheck.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Business
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.unit.dp

/**
 * A setting the organization may hold. Locked, the field keeps showing the organization's value,
 * is disabled, notes "Set by your organization" under it, and explains itself on a tap.
 *
 * @param description The field's label and value, such as "Count, 20". Locked, a screen reader
 *                    reads the whole setting as one item built from it.
 * @param content     Draws the field; its argument is whether the field is editable.
 */
@Composable
fun LockableSetting(
    locked: Boolean,
    description: String,
    onLockedClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (enabled: Boolean) -> Unit,
) {
    val lockedSemantics = if (locked) {
        Modifier.clearAndSetSemantics {
            contentDescription = "$description, set by your organization"
            onClick(label = "Learn why") {
                onLockedClick()
                true
            }
        }
    } else {
        Modifier
    }
    Column(modifier = modifier.then(lockedSemantics)) {
        Box {
            content(!locked)
            if (locked) {
                // A disabled field takes no taps, so this layer catches them to explain the lock
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable(onClick = onLockedClick),
                )
            }
        }
        if (locked) {
            SetByOrganizationNote(modifier = Modifier.padding(start = 4.dp, top = 4.dp))
        }
    }
}

@Composable
private fun SetByOrganizationNote(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            Icons.Default.Business,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = "Set by your organization",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Explains a locked setting and offers the way out the override gives. */
@Composable
fun LockedSettingDialog(
    onDismiss: () -> Unit,
    onUseOwnSettings: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.Business, contentDescription = null) },
        title = { Text("Set by your organization") },
        text = {
            Text("Your organization chose this setting for this phone. Ask your administrator to change it, or use your own settings instead. You can switch back at any time under Organization in Settings.")
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("OK") }
        },
        dismissButton = {
            TextButton(onClick = onUseOwnSettings) { Text("Use my own settings") }
        },
    )
}

/**
 * The Organization section on a managed phone: the hosts the organization added, and the switch
 * that trades the organization's settings for the user's own.
 */
@Composable
fun OrganizationSection(
    organization: OrganizationState,
    onOverrideChange: (Boolean) -> Unit,
) {
    Column {
        if (organization.endpointCount > 0) {
            val hosts = if (organization.endpointCount == 1) "1 host" else "${organization.endpointCount} hosts"
            Text(
                text = "Your organization added $hosts to the Ping screen.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (organization.showOverride) {
            if (organization.endpointCount > 0) Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = organization.overrideOn,
                        role = Role.Switch,
                        onValueChange = onOverrideChange,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Override organization settings",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Text(
                        text = if (organization.overrideOn) {
                            "Using your own settings instead of your organization's"
                        } else {
                            "Your organization manages some settings on this phone"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                // The row carries the toggle semantics, so the switch is not a second target
                Switch(checked = organization.overrideOn, onCheckedChange = null)
            }
        }
    }
}
