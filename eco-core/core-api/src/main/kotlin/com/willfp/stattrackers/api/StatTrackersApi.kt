package com.willfp.stattrackers.api

import com.willfp.stattrackers.api.stat.StatsManager
import org.bukkit.Bukkit

/** StatTrackers' public API, registered with Bukkit's services manager while StatTrackers is enabled. */
interface StatTrackersApi {
    /** Every loaded stat and target. */
    val stats: StatsManager

    companion object {
        @JvmStatic
        fun get(): StatTrackersApi =
            Bukkit.getServicesManager().load(StatTrackersApi::class.java) ?: error("StatTrackers is not enabled")
    }
}
