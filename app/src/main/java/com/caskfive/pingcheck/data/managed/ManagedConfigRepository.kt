package com.caskfive.pingcheck.data.managed

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.RestrictionsManager
import android.os.Bundle
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Holds the current managed configuration and updates it when the organization pushes a new one.
 * The platform only delivers that change to a receiver registered at runtime, so it is registered
 * here for the life of the process; a push made while the app is closed is read at the next start.
 */
@Singleton
class ManagedConfigRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val _config = MutableStateFlow(ManagedConfig.UNMANAGED)
    val config: StateFlow<ManagedConfig> = _config.asStateFlow()

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            refresh()
        }
    }

    init {
        // Listen before the first read, so a push that lands in between is not missed
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(Intent.ACTION_APPLICATION_RESTRICTIONS_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        refresh()
    }

    fun refresh() {
        _config.value = read()
    }

    private fun read(): ManagedConfig {
        val manager = context.getSystemService(Context.RESTRICTIONS_SERVICE) as? RestrictionsManager
            ?: return ManagedConfig.UNMANAGED
        return ManagedConfigParser.parse(manager.applicationRestrictions?.toPlainMap().orEmpty())
    }
}

/** Copies a restrictions bundle into plain Kotlin types: a nested bundle becomes a Map, an array a List. */
private fun Bundle.toPlainMap(): Map<String, Any?> = keySet().associateWith { key ->
    @Suppress("DEPRECATION")
    plainValue(get(key))
}

private fun plainValue(value: Any?): Any? = when (value) {
    is Bundle -> value.toPlainMap()
    is Array<*> -> value.map(::plainValue)
    else -> value
}
