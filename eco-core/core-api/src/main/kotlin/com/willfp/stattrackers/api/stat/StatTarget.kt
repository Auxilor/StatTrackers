package com.willfp.stattrackers.api.stat

import org.bukkit.inventory.ItemStack

/** A group of items trackers can be applied to, from `targets.yml`. */
interface StatTarget {
    val id: String

    /** The `slot` id: where items of this target gain stats, for example `hand` or `armor`. */
    val slot: String

    /** If [itemStack] is one of the target's `items`. */
    fun matches(itemStack: ItemStack): Boolean
}
