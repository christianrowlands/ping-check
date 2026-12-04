package com.caskfive.pingcheck.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import javax.inject.Inject

/**
 * Android 17 (API 37) blocks traffic to local network addresses for apps targeting API 37
 * unless the user grants [Manifest.permission.ACCESS_LOCAL_NETWORK]. The block also covers
 * ICMP sent by the ping binary, because it runs under the app's UID.
 */
interface LocalNetworkPermission {
    /** True when the permission is held, or when the OS does not require it. */
    fun isGranted(): Boolean

    /** True when pinging [host] needs a local network permission the app does not hold. */
    suspend fun isRequiredFor(host: String): Boolean
}

class SystemLocalNetworkPermission @Inject constructor(
    @ApplicationContext private val context: Context,
) : LocalNetworkPermission {

    override fun isGranted(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.CINNAMON_BUN) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_LOCAL_NETWORK,
        ) == PackageManager.PERMISSION_GRANTED
    }

    override suspend fun isRequiredFor(host: String): Boolean {
        if (isGranted()) return false
        // DNS queries to a LAN resolver stay allowed without the permission, so resolving here works.
        val address = withContext(Dispatchers.IO) {
            try {
                InetAddress.getByName(host)
            } catch (_: Exception) {
                null
            }
        } ?: return false
        return LocalNetworkAddresses.isLocal(address)
    }
}

/**
 * Address ranges Android 17 treats as local network destinations. The OS only enforces the
 * permission on broadcast-capable interfaces such as Wi-Fi and Ethernet, so this check can
 * over-report (for example a 10.x address reached over cellular or VPN), but never misses one.
 */
object LocalNetworkAddresses {

    fun isLocal(address: InetAddress): Boolean = when {
        address.isLoopbackAddress -> false
        address.isSiteLocalAddress || address.isLinkLocalAddress || address.isMulticastAddress -> true
        address is Inet4Address -> isCarrierGradeNat(address) || isLimitedBroadcast(address)
        address is Inet6Address -> isUniqueLocal(address)
        else -> false
    }

    /** 100.64.0.0/10 */
    private fun isCarrierGradeNat(address: Inet4Address): Boolean {
        val bytes = address.address
        return bytes[0].toInt() and 0xFF == 100 && bytes[1].toInt() and 0xC0 == 64
    }

    /** 255.255.255.255 */
    private fun isLimitedBroadcast(address: Inet4Address): Boolean =
        address.address.all { it.toInt() and 0xFF == 0xFF }

    /** fc00::/7 */
    private fun isUniqueLocal(address: Inet6Address): Boolean =
        address.address[0].toInt() and 0xFE == 0xFC
}
