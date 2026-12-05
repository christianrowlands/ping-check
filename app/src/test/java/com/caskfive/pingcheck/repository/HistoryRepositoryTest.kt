package com.caskfive.pingcheck.repository

import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test

class HistoryRepositoryTest {

    private val pingRepository = mockk<PingRepository>(relaxed = true)
    private val tracerouteRepository = mockk<TracerouteRepository>(relaxed = true)
    private val repository = HistoryRepository(mockk(relaxed = true), pingRepository, tracerouteRepository)

    @Test
    fun `retention of zero keeps history forever`() = runTest {
        repository.cleanupOldSessions(0)

        coVerify(exactly = 0) { pingRepository.deleteSessionsBefore(any()) }
        coVerify(exactly = 0) { tracerouteRepository.deleteSessionsBefore(any()) }
    }

    @Test
    fun `retention deletes sessions older than that many days`() = runTest {
        val cutoff = slot<Long>()
        val before = System.currentTimeMillis()

        repository.cleanupOldSessions(90)

        val after = System.currentTimeMillis()
        val ninetyDays = 90L * 24 * 60 * 60 * 1000
        coVerify { pingRepository.deleteSessionsBefore(capture(cutoff)) }
        coVerify { tracerouteRepository.deleteSessionsBefore(cutoff.captured) }
        assertTrue(cutoff.captured in (before - ninetyDays)..(after - ninetyDays))
    }
}
