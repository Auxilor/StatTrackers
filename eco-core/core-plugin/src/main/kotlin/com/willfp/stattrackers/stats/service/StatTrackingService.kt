package com.willfp.stattrackers.stats.service

import org.bukkit.entity.Player

/** Adds what a stat's counters count to the items that track it. */
class StatTrackingService(
    private val itemStore: StatItemStore
) {
    /** Adds [count] to [stat] on each distinct item [player] has in the stat's target slots that tracks it. */
    fun record(player: Player, stat: Stat, count: Double) {
        val items = stat.targets
            .asSequence()
            .flatMap { it.slotType.getItems(player) }
            .filter { stat in itemStore.statsToTrack(it) }
            .distinct()
            .toList()

        for (item in items) {
            itemStore.incrementIfTracked(item, stat, count)
        }
    }
}
