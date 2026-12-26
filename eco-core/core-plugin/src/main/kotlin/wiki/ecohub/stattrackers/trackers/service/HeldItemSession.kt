package wiki.ecohub.stattrackers.trackers.service

import wiki.ecohub.stattrackers.stats.service.Stat
import org.bukkit.Material

/** The item a player held when they opened the tracker menu, as it was then. */
class HeldItemSession(
    val slot: Int,
    val type: Material,
    val stats: Set<Stat>,
    /** The tracked stats past the menu's tracker area, kept on the item as they cannot be taken off. */
    val hiddenStats: Set<Stat>,
    val shownValues: Map<Stat, Double>
)
