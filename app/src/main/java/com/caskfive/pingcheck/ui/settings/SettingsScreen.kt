package com.caskfive.pingcheck.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import com.caskfive.pingcheck.ui.components.NumericTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.caskfive.pingcheck.data.managed.ManagedSetting

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val versionName = remember {
        context.packageManager
            .getPackageInfo(context.packageName, 0)
            .versionName ?: "unknown"
    }
    var showLockedDialog by rememberSaveable { mutableStateOf(false) }
    val explainLock = { showLockedDialog = true }
    val organization = state.organization

    if (showLockedDialog) {
        LockedSettingDialog(
            onDismiss = { showLockedDialog = false },
            onUseOwnSettings = {
                showLockedDialog = false
                viewModel.setOverride(true)
            },
        )
    }

    if (state.isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        // Theme Section
        SectionHeader("Appearance")
        Spacer(modifier = Modifier.height(8.dp))
        ThemeSelector(
            currentMode = state.themeMode,
            onModeSelected = viewModel::updateThemeMode,
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Default Ping Parameters
        SectionHeader("Default Ping Parameters")
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LockableSetting(
                locked = organization.isLocked(ManagedSetting.DEFAULT_COUNT),
                description = "Count, ${state.defaultCount}",
                onLockedClick = explainLock,
                modifier = Modifier.weight(1f),
            ) { enabled ->
                NumericTextField(
                    value = state.defaultCount,
                    onValueChange = viewModel::updateDefaultCount,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Count") },
                    enabled = enabled,
                )
            }
            LockableSetting(
                locked = organization.isLocked(ManagedSetting.DEFAULT_INTERVAL),
                description = "Interval (s), ${state.defaultInterval}",
                onLockedClick = explainLock,
                modifier = Modifier.weight(1f),
            ) { enabled ->
                NumericTextField(
                    value = state.defaultInterval,
                    onValueChange = viewModel::updateDefaultInterval,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Interval (s)") },
                    enabled = enabled,
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LockableSetting(
                locked = organization.isLocked(ManagedSetting.DEFAULT_PACKET_SIZE),
                description = "Packet Size (B), ${state.defaultPacketSize}",
                onLockedClick = explainLock,
                modifier = Modifier.weight(1f),
            ) { enabled ->
                NumericTextField(
                    value = state.defaultPacketSize,
                    onValueChange = viewModel::updateDefaultPacketSize,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Packet Size (B)") },
                    enabled = enabled,
                )
            }
            LockableSetting(
                locked = organization.isLocked(ManagedSetting.DEFAULT_TIMEOUT),
                description = "Timeout (s), ${state.defaultTimeout}",
                onLockedClick = explainLock,
                modifier = Modifier.weight(1f),
            ) { enabled ->
                NumericTextField(
                    value = state.defaultTimeout,
                    onValueChange = viewModel::updateDefaultTimeout,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Timeout (s)") },
                    enabled = enabled,
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // History Retention
        SectionHeader("History")
        Spacer(modifier = Modifier.height(8.dp))
        LockableSetting(
            locked = organization.isLocked(ManagedSetting.HISTORY_RETENTION),
            description = "History Retention, ${retentionLabel(state.historyRetentionDays)}",
            onLockedClick = explainLock,
        ) { enabled ->
            RetentionSelector(
                currentDays = state.historyRetentionDays,
                onDaysSelected = viewModel::updateHistoryRetentionDays,
                enabled = enabled,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Public IP Lookup — disabled until HTTP call is implemented
        SectionHeader("Network")
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "Public IP Lookup",
                        style = MaterialTheme.typography.bodyLarge,
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = "Coming soon",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
                Text(
                    text = "When enabled, queries an external service to display your public IP address. This sends a single HTTPS request to a third-party API.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            // TODO: Public IP HTTP call is not implemented yet. Re-enable this toggle
            // once the network call and privacy review are complete.
            Switch(
                checked = false,
                onCheckedChange = { /* disabled until feature is implemented */ },
                enabled = false,
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (organization.hasContent) {
            SectionHeader("Organization")
            Spacer(modifier = Modifier.height(8.dp))
            OrganizationSection(
                organization = organization,
                onOverrideChange = viewModel::setOverride,
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        // About Section
        SectionHeader("About")
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "PingCheck",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "v$versionName",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No data leaves your device except ping packets and DNS lookups.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "This product includes GeoLite2 data created by MaxMind, available from maxmind.com",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeSelector(
    currentMode: String,
    onModeSelected: (String) -> Unit,
) {
    val options = listOf(
        "system" to "System",
        "light" to "Light",
        "dark" to "Dark",
        "high_contrast" to "High Contrast",
    )
    var expanded by remember { mutableStateOf(false) }
    val currentLabel = options.firstOrNull { it.first == currentMode }?.second ?: "System"

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
    ) {
        OutlinedTextField(
            value = currentLabel,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            label = { Text("Theme") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { (value, label) ->
                DropdownMenuItem(
                    text = { Text(label) },
                    onClick = {
                        onModeSelected(value)
                        expanded = false
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RetentionSelector(
    currentDays: Int,
    onDaysSelected: (Int) -> Unit,
    enabled: Boolean = true,
) {
    val options = listOf(7, 30, 90, 0)
    var expanded by remember { mutableStateOf(false) }
    val currentLabel = retentionLabel(currentDays)

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = enabled && it },
    ) {
        OutlinedTextField(
            value = currentLabel,
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, enabled),
            label = { Text("History Retention") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            options.forEach { days ->
                DropdownMenuItem(
                    text = { Text(retentionLabel(days)) },
                    onClick = {
                        onDaysSelected(days)
                        expanded = false
                    },
                )
            }
        }
    }
}

/** An organization can set any number of days, not just the ones the menu offers. */
private fun retentionLabel(days: Int): String = when (days) {
    0 -> "Forever"
    1 -> "1 day"
    else -> "$days days"
}
