package com.caskfive.pingcheck.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.caskfive.pingcheck.data.managed.EffectiveSettings
import com.caskfive.pingcheck.data.managed.EffectiveSettingsRepository
import com.caskfive.pingcheck.data.managed.ManagedSetting
import com.caskfive.pingcheck.data.preferences.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsScreenState(
    val themeMode: String = "system",
    val defaultCount: Int = 4,
    val defaultInterval: Float = 1.0f,
    val defaultPacketSize: Int = 56,
    val defaultTimeout: Int = 10,
    val historyRetentionDays: Int = 30,
    val publicIpEnabled: Boolean = false,
    val organization: OrganizationState = OrganizationState(),
    val isLoading: Boolean = true,
)

/**
 * What the organization manages on this phone.
 *
 * @param locked          The settings it holds right now; a locked setting explains itself on a tap.
 * @param showOverride    True when it sets any value the override can lift, or the override is on.
 * @param endpointCount   How many hosts it added to the Ping screen.
 */
data class OrganizationState(
    val isManaged: Boolean = false,
    val overrideOn: Boolean = false,
    val showOverride: Boolean = false,
    val locked: Set<ManagedSetting> = emptySet(),
    val endpointCount: Int = 0,
) {
    fun isLocked(setting: ManagedSetting): Boolean = setting in locked

    /** False when the organization only changed what the Settings screen has nothing to show for. */
    val hasContent: Boolean get() = isManaged && (endpointCount > 0 || showOverride)

    companion object {
        fun from(settings: EffectiveSettings) = OrganizationState(
            isManaged = settings.isManaged,
            overrideOn = settings.overrideOn,
            // Stays while the override is on, even if the organization stopped managing settings,
            // since the switch is the only way back
            showOverride = settings.isManaged && (settings.config.managesSettings || settings.overrideOn),
            locked = settings.locked,
            endpointCount = settings.config.endpoints.size,
        )
    }
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager,
    private val effectiveSettingsRepository: EffectiveSettingsRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsScreenState())
    val state: StateFlow<SettingsScreenState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            effectiveSettingsRepository.settings.collectLatest { settings ->
                val prefs = settings.preferences
                _state.update {
                    it.copy(
                        themeMode = prefs.themeMode,
                        defaultCount = prefs.defaultCount,
                        defaultInterval = prefs.defaultInterval,
                        defaultPacketSize = prefs.defaultPacketSize,
                        defaultTimeout = prefs.defaultTimeout,
                        historyRetentionDays = prefs.historyRetentionDays,
                        publicIpEnabled = prefs.publicIpEnabled,
                        organization = OrganizationState.from(settings),
                        isLoading = false,
                    )
                }
            }
        }
    }

    fun updateThemeMode(mode: String) {
        viewModelScope.launch {
            preferencesManager.updateThemeMode(mode)
        }
    }

    fun updateDefaultCount(count: Int) {
        viewModelScope.launch {
            preferencesManager.updateDefaultCount(count.coerceAtLeast(1))
        }
    }

    fun updateDefaultInterval(interval: Float) {
        viewModelScope.launch {
            preferencesManager.updateDefaultInterval(interval)
        }
    }

    fun updateDefaultPacketSize(size: Int) {
        viewModelScope.launch {
            preferencesManager.updateDefaultPacketSize(size)
        }
    }

    fun updateDefaultTimeout(timeout: Int) {
        viewModelScope.launch {
            preferencesManager.updateDefaultTimeout(timeout)
        }
    }

    fun updateHistoryRetentionDays(days: Int) {
        viewModelScope.launch {
            preferencesManager.updateHistoryRetentionDays(days)
        }
    }

    fun updatePublicIpEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.updatePublicIpEnabled(enabled)
        }
    }

    /** Turns "Override organization settings" on or off. */
    fun setOverride(enabled: Boolean) {
        viewModelScope.launch {
            effectiveSettingsRepository.setOverride(enabled)
        }
    }
}
