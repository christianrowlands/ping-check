package com.caskfive.pingcheck

import android.app.Application
import com.caskfive.pingcheck.data.managed.EffectiveSettingsRepository
import com.caskfive.pingcheck.repository.HistoryRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class PingCheckApp : Application() {

    @Inject
    lateinit var historyRepository: HistoryRepository

    @Inject
    lateinit var effectiveSettingsRepository: EffectiveSettingsRepository

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            val retentionDays = effectiveSettingsRepository.settings.first().preferences.historyRetentionDays
            historyRepository.cleanupOldSessions(retentionDays)
        }
    }
}
