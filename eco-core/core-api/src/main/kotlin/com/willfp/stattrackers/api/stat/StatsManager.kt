package com.willfp.stattrackers.api.stat

import org.bukkit.inventory.ItemStack

/** Every loaded stat and target. */
interface StatsManager {
    /** Every loaded stat, sorted by id. */
    fun getStats(): Collection<Stat>

    fun getStat(id: String): Stat?

    /** Every target in `targets.yml`. */
    fun getTargets(): Collection<StatTarget>

    fun getTarget(id: String): StatTarget?

    /** The targets [itemStack] is one of. */
    fun getTargetsOf(itemStack: ItemStack): List<StatTarget>
}
