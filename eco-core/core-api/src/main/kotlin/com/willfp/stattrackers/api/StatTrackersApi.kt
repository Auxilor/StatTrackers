package com.willfp.stattrackers.api

import com.willfp.stattrackers.api.item.StatItemsManager
import com.willfp.stattrackers.api.menu.StatTrackerMenusManager
import com.willfp.stattrackers.api.stat.StatsManager
import com.willfp.stattrackers.api.tracker.StatTrackersManager
import org.bukkit.Bukkit

/** StatTrackers' public API, registered with Bukkit's services manager while StatTrackers is enabled. */
interface StatTrackersApi {
    /** Every loaded stat and target. */
    val stats: StatsManager

    /** The stats items track and their values: `/stattrackers set`, `add`, `subtract` and `stats`. */
    val items: StatItemsManager

    /** Tracker items, and putting trackers on and taking them off items: `/stattrackers give` and the menu. */
    val trackers: StatTrackersManager

    /** Opening the tracker menu: `/stattrackers`. */
    val menus: StatTrackerMenusManager

    /** Looks up the registered API. */
    companion object {
        /**
         * Gets the API from Bukkit's services manager.
         *
         * @return The API.
         * @throws IllegalStateException When StatTrackers is not enabled.
         */
        @JvmStatic
        fun get(): StatTrackersApi =
            Bukkit.getServicesManager().load(StatTrackersApi::class.java) ?: error("StatTrackers is not enabled")
    }
}
