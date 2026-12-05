package com.caskfive.pingcheck.data.managed

import com.caskfive.pingcheck.data.managed.ManagedConfigKeys as K
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ManagedConfigParserTest {

    private fun endpoint(host: Any?, name: Any? = null) = mapOf(K.ENDPOINT_HOST to host, K.ENDPOINT_NAME to name)

    @Test
    fun `no restrictions is unmanaged`() {
        val config = ManagedConfigParser.parse(emptyMap())
        assertFalse(config.isManaged)
        assertEquals(ManagedConfig.UNMANAGED, config)
    }

    @Test
    fun `schema defaults pushed by an EMM lock nothing`() {
        val config = ManagedConfigParser.parse(
            mapOf(
                K.ENDPOINT_LIST to "",
                K.SHOW_BUILT_IN_ENDPOINTS to true,
                K.DEFAULT_COUNT to -1,
                K.DEFAULT_INTERVAL to "",
                K.DEFAULT_PACKET_SIZE to -1,
                K.DEFAULT_TIMEOUT to -1,
                K.HISTORY_RETENTION_DAYS to -1,
            )
        )
        assertTrue(config.isManaged)
        assertFalse(config.managesSettings)
        assertTrue(config.endpoints.isEmpty())
        assertTrue(config.showBuiltInEndpoints)
    }

    @Test
    fun `bundle array endpoints keep their order and names`() {
        val config = ManagedConfigParser.parse(
            mapOf(
                K.ENDPOINTS to listOf(
                    endpoint("vpn.example.com", "Corporate VPN"),
                    endpoint("10.0.0.1"),
                    endpoint(" 2001:db8::1 ", "  "),
                )
            )
        )
        assertEquals(
            listOf(
                ManagedEndpoint("vpn.example.com", "Corporate VPN"),
                ManagedEndpoint("10.0.0.1", null),
                ManagedEndpoint("2001:db8::1", null),
            ),
            config.endpoints,
        )
    }

    @Test
    fun `invalid and malformed endpoints are skipped`() {
        val config = ManagedConfigParser.parse(
            mapOf(
                K.ENDPOINTS to listOf(
                    endpoint("bad host; rm -rf"),
                    endpoint(null, "No host"),
                    endpoint(42),
                    "not a bundle",
                    endpoint("good.example.com"),
                )
            )
        )
        assertEquals(listOf(ManagedEndpoint("good.example.com", null)), config.endpoints)
    }

    @Test
    fun `text list accepts bare hosts and Name=host on commas and new lines`() {
        val config = ManagedConfigParser.parse(
            mapOf(K.ENDPOINT_LIST to "Corporate VPN=vpn.example.com, 10.0.0.1\nPrinter = printer.local;;")
        )
        assertEquals(
            listOf(
                ManagedEndpoint("vpn.example.com", "Corporate VPN"),
                ManagedEndpoint("10.0.0.1", null),
                ManagedEndpoint("printer.local", "Printer"),
            ),
            config.endpoints,
        )
    }

    @Test
    fun `bundle array comes before the text list and duplicates keep the first`() {
        val config = ManagedConfigParser.parse(
            mapOf(
                K.ENDPOINTS to listOf(endpoint("VPN.example.com", "VPN")),
                K.ENDPOINT_LIST to "Other=vpn.example.com, 10.0.0.1",
            )
        )
        assertEquals(
            listOf(ManagedEndpoint("VPN.example.com", "VPN"), ManagedEndpoint("10.0.0.1", null)),
            config.endpoints,
        )
    }

    @Test
    fun `pasted URLs are reduced to their host`() {
        val config = ManagedConfigParser.parse(
            mapOf(
                K.ENDPOINTS to listOf(
                    endpoint("https://vpn.example.com:443/login?next=home", "VPN"),
                    endpoint("http://[2001:db8::1]:8080/"),
                    endpoint("ftp://user@files.example.com"),
                ),
                K.ENDPOINT_LIST to "Portal=https://portal.example.com/, fe80::1",
            )
        )
        assertEquals(
            listOf(
                ManagedEndpoint("vpn.example.com", "VPN"),
                ManagedEndpoint("2001:db8::1", null),
                ManagedEndpoint("files.example.com", null),
                ManagedEndpoint("portal.example.com", "Portal"),
                ManagedEndpoint("fe80::1", null),
            ),
            config.endpoints,
        )
    }

    @Test
    fun `endpoint list is capped at 50`() {
        val hosts = (1..80).joinToString(",") { "10.0.0.$it" }
        assertEquals(50, ManagedConfigParser.parse(mapOf(K.ENDPOINT_LIST to hosts)).endpoints.size)
    }

    @Test
    fun `ping defaults within range are read`() {
        val config = ManagedConfigParser.parse(
            mapOf(
                K.DEFAULT_COUNT to 20,
                K.DEFAULT_INTERVAL to "0.5",
                K.DEFAULT_PACKET_SIZE to 1400,
                K.DEFAULT_TIMEOUT to 5,
                K.HISTORY_RETENTION_DAYS to 0,
            )
        )
        assertEquals(20, config.defaultCount)
        assertEquals(0.5f, config.defaultInterval)
        assertEquals(1400, config.defaultPacketSize)
        assertEquals(5, config.defaultTimeout)
        assertEquals(0, config.historyRetentionDays)
        assertTrue(config.managesSettings)
    }

    @Test
    fun `values entered as raw strings are read`() {
        val config = ManagedConfigParser.parse(
            mapOf(
                K.DEFAULT_COUNT to " 10 ",
                K.SHOW_BUILT_IN_ENDPOINTS to "FALSE",
                K.HISTORY_RETENTION_DAYS to "90",
            )
        )
        assertEquals(10, config.defaultCount)
        assertFalse(config.showBuiltInEndpoints)
        assertEquals(90, config.historyRetentionDays)
    }

    @Test
    fun `out of range and malformed values are ignored`() {
        val config = ManagedConfigParser.parse(
            mapOf(
                K.DEFAULT_COUNT to 0,
                K.DEFAULT_INTERVAL to "0.1",
                K.DEFAULT_PACKET_SIZE to 9000,
                K.DEFAULT_TIMEOUT to "soon",
                K.HISTORY_RETENTION_DAYS to -5,
                K.SHOW_BUILT_IN_ENDPOINTS to "maybe",
            )
        )
        assertNull(config.defaultCount)
        assertNull(config.defaultInterval)
        assertNull(config.defaultPacketSize)
        assertNull(config.defaultTimeout)
        assertNull(config.historyRetentionDays)
        assertTrue(config.showBuiltInEndpoints)
        assertFalse(config.managesSettings)
    }
}
