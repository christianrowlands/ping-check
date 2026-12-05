package com.caskfive.pingcheck.ui.settings

import com.caskfive.pingcheck.data.managed.ManagedConfig
import com.caskfive.pingcheck.data.managed.ManagedEndpoint
import com.caskfive.pingcheck.data.managed.SettingsPolicy
import com.caskfive.pingcheck.data.preferences.AppPreferences
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OrganizationStateTest {

    private val user = AppPreferences()

    private fun state(config: ManagedConfig, override: Boolean = false) =
        OrganizationState.from(SettingsPolicy.resolve(user.copy(mdmOverride = override), config))

    @Test
    fun `unmanaged phone has no Organization section`() {
        val state = state(ManagedConfig.UNMANAGED)
        assertFalse(state.isManaged)
        assertFalse(state.hasContent)
    }

    @Test
    fun `a configuration that only hides the built-ins shows no empty section`() {
        val state = state(ManagedConfig(isManaged = true, showBuiltInEndpoints = false))
        assertTrue(state.isManaged)
        assertFalse(state.showOverride)
        assertFalse(state.hasContent)
    }

    @Test
    fun `endpoints alone show the section without the override switch`() {
        val state = state(ManagedConfig(isManaged = true, endpoints = listOf(ManagedEndpoint("10.0.0.1", null))))
        assertEquals(1, state.endpointCount)
        assertFalse(state.showOverride)
        assertTrue(state.hasContent)
    }

    @Test
    fun `managed settings show the override switch`() {
        val state = state(ManagedConfig(isManaged = true, defaultCount = 20))
        assertTrue(state.showOverride)
        assertFalse(state.overrideOn)
        assertTrue(state.hasContent)
    }

    @Test
    fun `switch stays while the override is on even after the organization stops managing settings`() {
        val state = state(ManagedConfig(isManaged = true), override = true)
        assertTrue(state.showOverride)
        assertTrue(state.overrideOn)
        assertTrue(state.hasContent)
    }
}
