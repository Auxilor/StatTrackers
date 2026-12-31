package wiki.ecohub.stattrackers.targets.service

import org.bukkit.Material
import org.bukkit.inventory.ItemStack

/** The loaded targets, and which items can have trackers. */
class TargetService {
    @Volatile
    private var targets: Map<String, StatTarget> = emptyMap()

    fun reload(loaded: List<StatTarget>) {
        targets = loaded.associateBy { it.id }
    }

    fun all(): Collection<StatTarget> = targets.values

    fun find(id: String?): StatTarget? = targets[id]

    /** The targets [item] is one of. */
    fun targetsOf(item: ItemStack): List<StatTarget> = targets.values.filter { it.matches(item) }

    /** If [item] is a single item of some target, so it can have trackers. */
    fun canTrackStats(item: ItemStack): Boolean =
        item.amount == 1 && item.type != Material.AIR && targets.values.any { it.matches(item) }
}
