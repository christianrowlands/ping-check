package com.caskfive.pingcheck.ui.ping

import com.caskfive.pingcheck.data.db.FavoriteEntity
import com.caskfive.pingcheck.data.managed.ManagedConfig
import com.caskfive.pingcheck.data.managed.ManagedEndpoint
import org.junit.Assert.assertEquals
import org.junit.Test

class QuickTargetsTest {

    private val favorites = listOf(
        FavoriteEntity(id = 1, host = "home.example.com", displayName = "Home"),
        FavoriteEntity(id = 2, host = "192.168.1.1"),
    )

    @Test
    fun `unmanaged phone shows built-ins then favorites`() {
        val targets = QuickTargets.build(ManagedConfig.UNMANAGED, favorites)
        assertEquals(listOf("8.8.8.8", "1.1.1.1", "home.example.com", "192.168.1.1"), targets.map { it.host })
        assertEquals(QuickTargetSource.USER, targets.last().source)
    }

    @Test
    fun `organization endpoints come first and favorites stay`() {
        val config = ManagedConfig(
            isManaged = true,
            endpoints = listOf(ManagedEndpoint("vpn.example.com", "VPN"), ManagedEndpoint("10.0.0.1", null)),
        )
        val targets = QuickTargets.build(config, favorites)

        assertEquals(
            listOf("vpn.example.com", "10.0.0.1", "8.8.8.8", "1.1.1.1", "home.example.com", "192.168.1.1"),
            targets.map { it.host },
        )
        assertEquals(QuickTargetSource.ORGANIZATION, targets[0].source)
        assertEquals("VPN", targets[0].displayName)
    }

    @Test
    fun `organization can hide the built-ins`() {
        val config = ManagedConfig(isManaged = true, showBuiltInEndpoints = false)
        val targets = QuickTargets.build(config, favorites)
        assertEquals(listOf("home.example.com", "192.168.1.1"), targets.map { it.host })
    }

    @Test
    fun `a host listed twice shows once under its first source`() {
        val config = ManagedConfig(isManaged = true, endpoints = listOf(ManagedEndpoint("8.8.8.8", "Org DNS")))
        val targets = QuickTargets.build(config, favorites + FavoriteEntity(id = 3, host = "HOME.example.com"))

        assertEquals(listOf("8.8.8.8", "1.1.1.1", "home.example.com", "192.168.1.1"), targets.map { it.host })
        assertEquals(QuickTargetSource.ORGANIZATION, targets[0].source)
    }
}
