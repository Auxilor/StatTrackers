package wiki.ecohub.stattrackers.trackers.service

import org.bukkit.inventory.ItemStack

/** What closing the tracker menu gives back to the player. */
class TrackerChanges(
    /** The items to give back. */
    val returned: List<ItemStack>,
    /** The trackers given back because their stat cannot go on the held item. */
    val rejected: List<ItemStack>
)
