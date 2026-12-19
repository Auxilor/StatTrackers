package wiki.ecohub.stattrackers.stats.service

import org.bukkit.inventory.ItemStack
import wiki.ecohub.rules.counter.Counter

/** What a stat registers with eco while it is loaded. */
class StatRegistrations(
    /** The tracker item `/stattrackers give` hands out and the menu shows. */
    val trackerItem: ItemStack,
    /** The `counters`, bound while the stat is loaded. */
    val counters: List<Counter>
)
