package com.caskfive.pingcheck.data.managed

import com.caskfive.pingcheck.data.preferences.AppPreferences
import com.caskfive.pingcheck.data.preferences.PreferencesManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/** A setting on the Settings screen that the organization can set through the managed configuration. */
enum class ManagedSetting {
    DEFAULT_COUNT,
    DEFAULT_INTERVAL,
    DEFAULT_PACKET_SIZE,
    DEFAULT_TIMEOUT,
    HISTORY_RETENTION,
}

/**
 * The settings the app runs with.
 *
 * @param preferences The values in effect: the organization's where it set them, else the user's.
 * @param locked      The settings the organization holds right now. Empty with the override on.
 * @param config      The managed configuration, which still applies with the override on for the
 *                    endpoint list, since it only adds hosts.
 */
data class EffectiveSettings(
    val preferences: AppPreferences,
    val locked: Set<ManagedSetting>,
    val config: ManagedConfig,
) {
    val isManaged: Boolean get() = config.isManaged
    val overrideOn: Boolean get() = preferences.mdmOverride
}

/** Decides which values win between the user's preferences and the organization's. */
object SettingsPolicy {

    fun resolve(user: AppPreferences, config: ManagedConfig): EffectiveSettings {
        if (!config.isManaged || user.mdmOverride) {
            return EffectiveSettings(user, emptySet(), config)
        }

        val locked = buildSet {
            if (config.defaultCount != null) add(ManagedSetting.DEFAULT_COUNT)
            if (config.defaultInterval != null) add(ManagedSetting.DEFAULT_INTERVAL)
            if (config.defaultPacketSize != null) add(ManagedSetting.DEFAULT_PACKET_SIZE)
            if (config.defaultTimeout != null) add(ManagedSetting.DEFAULT_TIMEOUT)
            if (config.historyRetentionDays != null) add(ManagedSetting.HISTORY_RETENTION)
        }
        val effective = user.copy(
            defaultCount = config.defaultCount ?: user.defaultCount,
            defaultInterval = config.defaultInterval ?: user.defaultInterval,
            defaultPacketSize = config.defaultPacketSize ?: user.defaultPacketSize,
            defaultTimeout = config.defaultTimeout ?: user.defaultTimeout,
            historyRetentionDays = config.historyRetentionDays ?: user.historyRetentionDays,
        )
        return EffectiveSettings(effective, locked, config)
    }
}

/** The one place screens read settings from, so a managed value is honored everywhere. */
@Singleton
class EffectiveSettingsRepository @Inject constructor(
    private val preferencesManager: PreferencesManager,
    private val managedConfigRepository: ManagedConfigRepository,
) {
    val settings: Flow<EffectiveSettings> =
        combine(preferencesManager.preferences, managedConfigRepository.config, SettingsPolicy::resolve)

    /**
     * Turns the override on or off. Turning it on keeps the organization's values as the user's
     * starting point; turning it off hands control back to the organization.
     */
    suspend fun setOverride(enabled: Boolean) = overrideLock.withLock {
        // One change at a time, so a quick on then off cannot land in the wrong order
        val seed = if (enabled) settings.first().preferences else null
        preferencesManager.setMdmOverride(enabled, seed)
    }

    private val overrideLock = Mutex()
}
