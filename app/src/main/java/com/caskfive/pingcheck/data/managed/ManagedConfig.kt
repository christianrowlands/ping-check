package com.caskfive.pingcheck.data.managed

import com.caskfive.pingcheck.domain.ping.PingLimits
import com.caskfive.pingcheck.util.InputValidator

/** One host the organization lists on the Ping screen. */
data class ManagedEndpoint(
    val host: String,
    val name: String?,
)

/**
 * The app's managed configuration (MDM restrictions), already validated. A setting the organization
 * did not set, or set to a value outside its range, is null so it never locks anything.
 *
 * @param isManaged True when the organization pushed any managed configuration at all.
 */
data class ManagedConfig(
    val isManaged: Boolean = false,
    val endpoints: List<ManagedEndpoint> = emptyList(),
    val showBuiltInEndpoints: Boolean = true,
    val defaultCount: Int? = null,
    val defaultInterval: Float? = null,
    val defaultPacketSize: Int? = null,
    val defaultTimeout: Int? = null,
    val historyRetentionDays: Int? = null,
) {
    /** True when the organization sets any value on the Settings screen, which the override can lift. */
    val managesSettings: Boolean
        get() = listOf(defaultCount, defaultInterval, defaultPacketSize, defaultTimeout, historyRetentionDays)
            .any { it != null }

    companion object {
        val UNMANAGED = ManagedConfig()
    }
}

/** The managed configuration keys, as declared in `res/xml/app_restrictions.xml`. */
object ManagedConfigKeys {
    const val ENDPOINTS = "managed_endpoints"
    const val ENDPOINT_HOST = "endpoint_host"
    const val ENDPOINT_NAME = "endpoint_name"
    const val ENDPOINT_LIST = "endpoint_list"
    const val SHOW_BUILT_IN_ENDPOINTS = "show_builtin_endpoints"
    const val DEFAULT_COUNT = "default_count"
    const val DEFAULT_INTERVAL = "default_interval"
    const val DEFAULT_PACKET_SIZE = "default_packet_size"
    const val DEFAULT_TIMEOUT = "default_timeout"
    const val HISTORY_RETENTION_DAYS = "history_retention_days"
}

/**
 * Turns the raw restriction values into a [ManagedConfig]. The input is plain Kotlin types (a
 * nested bundle is a Map, a bundle array is a List) so this runs in JVM unit tests.
 *
 * Values are read leniently, because some EMMs only offer raw key/value entry: a number may arrive
 * as a string and a boolean as "true" or "false". Anything malformed is ignored.
 */
object ManagedConfigParser {

    /** The schema's "not set" value for the integer keys, which EMMs may push as the default. */
    private const val NOT_SET = -1

    private const val MAX_ENDPOINTS = 50
    private const val MAX_NAME_LENGTH = 64
    private val RETENTION_DAYS = 0..3650
    private val LIST_SEPARATORS = Regex("[,;\\n]")

    fun parse(values: Map<String, Any?>): ManagedConfig {
        if (values.isEmpty()) return ManagedConfig.UNMANAGED
        return ManagedConfig(
            isManaged = true,
            endpoints = parseEndpoints(values),
            showBuiltInEndpoints = values[ManagedConfigKeys.SHOW_BUILT_IN_ENDPOINTS].asBoolean() ?: true,
            defaultCount = values[ManagedConfigKeys.DEFAULT_COUNT].asInt()?.takeIf { it in PingLimits.COUNT },
            defaultInterval = values[ManagedConfigKeys.DEFAULT_INTERVAL].asFloat()?.takeIf { it in PingLimits.INTERVAL_SECONDS },
            defaultPacketSize = values[ManagedConfigKeys.DEFAULT_PACKET_SIZE].asInt()?.takeIf { it in PingLimits.PACKET_SIZE_BYTES },
            defaultTimeout = values[ManagedConfigKeys.DEFAULT_TIMEOUT].asInt()?.takeIf { it in PingLimits.TIMEOUT_SECONDS },
            historyRetentionDays = values[ManagedConfigKeys.HISTORY_RETENTION_DAYS].asInt()?.takeIf { it in RETENTION_DAYS },
        )
    }

    /**
     * Reads the endpoint bundle array first, then the text list, in the order the organization
     * gave them. An invalid host is skipped, and a host listed twice keeps its first entry.
     */
    private fun parseEndpoints(values: Map<String, Any?>): List<ManagedEndpoint> {
        val fromBundles = (values[ManagedConfigKeys.ENDPOINTS] as? List<*>).orEmpty().mapNotNull { entry ->
            val bundle = entry as? Map<*, *> ?: return@mapNotNull null
            endpoint(bundle[ManagedConfigKeys.ENDPOINT_HOST] as? String, bundle[ManagedConfigKeys.ENDPOINT_NAME] as? String)
        }
        val fromText = (values[ManagedConfigKeys.ENDPOINT_LIST] as? String).orEmpty()
            .split(LIST_SEPARATORS)
            .mapNotNull { entry ->
                // "Name=host" or a bare host; hostnames never contain '=' so the last one splits
                if ('=' in entry) endpoint(entry.substringAfterLast('='), entry.substringBeforeLast('='))
                else endpoint(entry, null)
            }
        return (fromBundles + fromText)
            .distinctBy { it.host.lowercase() }
            .take(MAX_ENDPOINTS)
    }

    private fun endpoint(host: String?, name: String?): ManagedEndpoint? {
        val trimmedHost = hostFromUrl(host?.trim().orEmpty())
        if (!InputValidator.isValidHost(trimmedHost)) return null
        val trimmedName = name?.trim()?.take(MAX_NAME_LENGTH)?.ifBlank { null }
        return ManagedEndpoint(host = trimmedHost, name = trimmedName)
    }

    /**
     * Admins often paste a URL where a host belongs, so "https://vpn.example.com:443/login" becomes
     * "vpn.example.com". Anything without a scheme is left alone, so a bare IPv6 address is kept whole.
     */
    private fun hostFromUrl(value: String): String {
        if ("://" !in value) return value
        val authority = value.substringAfter("://").substringBefore('/').substringBefore('?')
            .substringBefore('#').substringAfterLast('@')
        return if (authority.startsWith('[')) {
            authority.substringAfter('[').substringBefore(']')
        } else {
            authority.substringBefore(':')
        }
    }

    private fun Any?.asInt(): Int? = when (this) {
        is Int -> this
        is Long -> toInt()
        is String -> trim().toIntOrNull()
        else -> null
    }?.takeIf { it != NOT_SET }

    private fun Any?.asFloat(): Float? = when (this) {
        is Float -> this
        is Double -> toFloat()
        is Int -> toFloat()
        is String -> trim().toFloatOrNull()
        else -> null
    }

    private fun Any?.asBoolean(): Boolean? = when (this) {
        is Boolean -> this
        is String -> trim().lowercase().toBooleanStrictOrNull()
        else -> null
    }
}
