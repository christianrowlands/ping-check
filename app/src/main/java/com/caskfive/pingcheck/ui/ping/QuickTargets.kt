package com.caskfive.pingcheck.ui.ping

import com.caskfive.pingcheck.data.db.FavoriteEntity
import com.caskfive.pingcheck.data.managed.ManagedConfig

/** Where a host chip on the Ping screen comes from. */
enum class QuickTargetSource { ORGANIZATION, BUILT_IN, USER }

data class FavoriteDisplay(
    val host: String,
    val displayName: String?,
    val source: QuickTargetSource,
)

/**
 * Builds the row of host chips: the organization's endpoints first, since they are there to help
 * troubleshoot, then the built-in public resolvers (unless the organization hid them), then the
 * user's own favorites. A host appears once, under its first source. The organization's list only
 * adds chips, so the user can still save and remove their own hosts, including one it also lists.
 */
object QuickTargets {

    private val BUILT_IN = listOf(
        FavoriteDisplay(host = "8.8.8.8", displayName = "Google DNS", source = QuickTargetSource.BUILT_IN),
        FavoriteDisplay(host = "1.1.1.1", displayName = "Cloudflare", source = QuickTargetSource.BUILT_IN),
    )

    fun build(config: ManagedConfig, favorites: List<FavoriteEntity>): List<FavoriteDisplay> {
        val organization = config.endpoints.map {
            FavoriteDisplay(host = it.host, displayName = it.name, source = QuickTargetSource.ORGANIZATION)
        }
        val builtIn = if (config.showBuiltInEndpoints) BUILT_IN else emptyList()
        val user = favorites.map {
            FavoriteDisplay(host = it.host, displayName = it.displayName, source = QuickTargetSource.USER)
        }
        return (organization + builtIn + user).distinctBy { it.host.lowercase() }
    }
}
