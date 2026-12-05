package com.caskfive.pingcheck.domain.ping

/**
 * The ranges a ping run accepts. The Ping screen clamps a run's values to these, and a managed
 * configuration value outside them is ignored.
 */
object PingLimits {
    val COUNT = 1..10_000
    val INTERVAL_SECONDS = 0.2f..60f
    val PACKET_SIZE_BYTES = 8..1472
    val TIMEOUT_SECONDS = 1..60
}
