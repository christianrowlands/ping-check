package com.caskfive.pingcheck.data.managed

import com.caskfive.pingcheck.data.preferences.AppPreferences
import com.caskfive.pingcheck.data.preferences.PreferencesManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class EffectiveSettingsRepositoryTest {

    private val user = AppPreferences(defaultCount = 4, defaultPacketSize = 56, historyRetentionDays = 0)
    private val organization = ManagedConfig(
        isManaged = true,
        defaultCount = 20,
        defaultPacketSize = 1400,
        historyRetentionDays = 7,
    )

    private val stored = MutableStateFlow(user)
    private val preferencesManager = mockk<PreferencesManager> {
        every { preferences } returns stored
        coEvery { setMdmOverride(any(), any()) } answers {
            val seed = secondArg<AppPreferences?>()
            val base = seed?.let {
                stored.value.copy(
                    defaultCount = it.defaultCount,
                    defaultInterval = it.defaultInterval,
                    defaultPacketSize = it.defaultPacketSize,
                    defaultTimeout = it.defaultTimeout,
                    historyRetentionDays = it.historyRetentionDays,
                )
            } ?: stored.value
            stored.value = base.copy(mdmOverride = firstArg())
        }
    }
    private val managedConfigRepository = mockk<ManagedConfigRepository> {
        every { config } returns MutableStateFlow(organization)
    }
    private val repository = EffectiveSettingsRepository(preferencesManager, managedConfigRepository)

    @Test
    fun `turning the override on keeps the organization's values as the user's own`() = runTest {
        repository.setOverride(true)

        coVerify { preferencesManager.setMdmOverride(true, match { it.defaultCount == 20 && it.defaultPacketSize == 1400 }) }
        assertEquals(20, stored.value.defaultCount)
        assertEquals(1400, stored.value.defaultPacketSize)
        assertEquals(7, stored.value.historyRetentionDays)
    }

    @Test
    fun `turning the override off gives the organization its settings back`() = runTest {
        repository.setOverride(true)
        stored.value = stored.value.copy(defaultCount = 50) // the user edits Count while it is theirs

        repository.setOverride(false)

        coVerify { preferencesManager.setMdmOverride(false, null) }
        val settings = SettingsPolicy.resolve(stored.value, organization)
        assertEquals(20, settings.preferences.defaultCount)
        assertEquals(
            setOf(ManagedSetting.DEFAULT_COUNT, ManagedSetting.DEFAULT_PACKET_SIZE, ManagedSetting.HISTORY_RETENTION),
            settings.locked,
        )
    }
}
