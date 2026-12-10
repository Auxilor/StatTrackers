package com.willfp.stattrackers.stats.integration

import com.willfp.stattrackers.stats.service.Stat
import com.willfp.stattrackers.stats.service.StatTrackingService
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.rules.counter.Accumulator

/** Feeds what one stat's counters count into [StatTrackingService], on the player's region. */
class StatAccumulator(
    private val plugin: EcoPlugin,
    private val stat: Stat,
    private val tracking: StatTrackingService
) : Accumulator {
    override fun accept(player: Player, count: Double) {
        player.runOwned(plugin) {
            tracking.record(player, stat, count)
        }
    }
}
