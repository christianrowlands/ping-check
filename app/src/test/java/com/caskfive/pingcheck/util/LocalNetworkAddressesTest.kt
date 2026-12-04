package com.caskfive.pingcheck.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.InetAddress

class LocalNetworkAddressesTest {

    private fun isLocal(literal: String) = LocalNetworkAddresses.isLocal(InetAddress.getByName(literal))

    @Test
    fun `private IPv4 ranges are local`() {
        listOf("10.0.0.1", "172.16.0.1", "172.31.255.254", "192.168.1.1").forEach {
            assertTrue(it, isLocal(it))
        }
    }

    @Test
    fun `link local, carrier grade NAT, multicast and broadcast are local`() {
        listOf("169.254.10.20", "100.64.0.1", "100.127.255.254", "224.0.0.251", "255.255.255.255").forEach {
            assertTrue(it, isLocal(it))
        }
    }

    @Test
    fun `IPv6 link local, unique local and multicast are local`() {
        listOf("fe80::1", "fd12:3456:789a::1", "fc00::1", "ff02::1").forEach {
            assertTrue(it, isLocal(it))
        }
    }

    @Test
    fun `public and loopback addresses are not local`() {
        listOf(
            "8.8.8.8", "1.1.1.1", "172.32.0.1", "100.63.255.255", "100.128.0.1",
            "127.0.0.1", "::1", "2001:4860:4860::8888",
        ).forEach {
            assertFalse(it, isLocal(it))
        }
    }
}
