package com.caskfive.pingcheck.data.managed

import com.caskfive.pingcheck.data.preferences.AppPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsPolicyTest {

    private val user = AppPreferences(
        defaultCount = 4,
        defaultInterval = 1.0f,
        defaultPacketSize = 56,
        defaultTimeout = 10,
        historyRetentionDays = 0,
    )

    private val organization = ManagedConfig(
        isManaged = true,
        defaultCount = 20,
        defaultPacketSize = 1400,
        historyRetentionDays = 7,
    )

    @Test
    fun `unmanaged phone uses the user's settings`() {
        val settings = SettingsPolicy.resolve(user, ManagedConfig.UNMANAGED)
        assertEquals(user, settings.preferences)
        assertTrue(settings.locked.isEmpty())
    }

    @Test
    fun `organization values win and lock only what it set`() {
        val settings = SettingsPolicy.resolve(user, organization)

        assertEquals(20, settings.preferences.defaultCount)
        assertEquals(1.0f, settings.preferences.defaultInterval)
        assertEquals(1400, settings.preferences.defaultPacketSize)
        assertEquals(10, settings.preferences.defaultTimeout)
        assertEquals(7, settings.preferences.historyRetentionDays)
        assertEquals(
            setOf(ManagedSetting.DEFAULT_COUNT, ManagedSetting.DEFAULT_PACKET_SIZE, ManagedSetting.HISTORY_RETENTION),
            settings.locked,
        )
    }

    @Test
    fun `override gives the user's settings back and unlocks everything`() {
        val overridden = user.copy(mdmOverride = true)
        val settings = SettingsPolicy.resolve(overridden, organization)

        assertEquals(overridden, settings.preferences)
        assertTrue(settings.locked.isEmpty())
        assertTrue(settings.overrideOn)
        assertTrue(settings.isManaged)
    }

    @Test
    fun `override keeps the organization's endpoints`() {
        val config = organization.copy(endpoints = listOf(ManagedEndpoint("vpn.example.com", "VPN")))
        val settings = SettingsPolicy.resolve(user.copy(mdmOverride = true), config)
        assertEquals(config.endpoints, settings.config.endpoints)
    }
}
