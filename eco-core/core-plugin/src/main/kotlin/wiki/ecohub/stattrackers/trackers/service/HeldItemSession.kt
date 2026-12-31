package wiki.ecohub.stattrackers.trackers.service

import wiki.ecohub.stattrackers.stats.service.Stat
import org.bukkit.Material

/** The item a player held when they opened the tracker menu, as it was then. */
class HeldItemSession(
    val slot: Int,
    val type: Material,
    val stats: Set<Stat>,
    /**
     * The tracked stats the menu does not show, kept on the item as they cannot be taken off: those built
     * into the item and those past the menu's tracker area.
     */
    val hiddenStats: Set<Stat>,
    val shownValues: Map<Stat, Double>
)
