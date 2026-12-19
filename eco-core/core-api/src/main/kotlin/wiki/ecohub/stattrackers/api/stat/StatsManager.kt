package wiki.ecohub.stattrackers.api.stat

import org.bukkit.inventory.ItemStack

/** Every loaded stat and target. */
interface StatsManager {
    /** Every loaded stat, sorted by id. */
    fun getStats(): Collection<Stat>

    /** The stat with [id], or null when there is none. */
    fun getStat(id: String): Stat?

    /** Every target in `targets.yml`. */
    fun getTargets(): Collection<StatTarget>

    /** The target with [id], or null when there is none. */
    fun getTarget(id: String): StatTarget?

    /** The targets [itemStack] is one of. */
    fun getTargetsOf(itemStack: ItemStack): List<StatTarget>
}
