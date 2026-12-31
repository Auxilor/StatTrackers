package wiki.ecohub.stattrackers.api.tracker

import wiki.ecohub.stattrackers.api.stat.Stat
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** Tracker items, and putting trackers on and taking them off items, as the tracker menu does. */
interface StatTrackersManager {
    /** The stat [itemStack] is the tracker of, or null when it is not the tracker of a loaded stat. */
    fun getTrackerStat(itemStack: ItemStack): Stat?

    /** A new tracker of [stat], as `/stattrackers give` hands out; null when the stat is not loaded. */
    fun createTracker(stat: Stat): ItemStack?

    /** The value a tracker carries after being taken off an item, restored when it is put on again. */
    fun getTrackerValue(itemStack: ItemStack): Double

    /** Sets the value a tracker carries, as [getTrackerValue] reads it. */
    fun setTrackerValue(itemStack: ItemStack, value: Double)

    /**
     * [player] puts the tracker of [stat] on [itemStack] with [value], as the tracker menu does: fires
     * `StatTrackerApplyEvent`. Takes no tracker item from the player.
     *
     * @return False, with nothing changed, when the stat is not loaded, [itemStack] cannot track stats,
     * already tracks the stat or is not one of its targets, or the event was cancelled.
     */
    fun applyTracker(player: Player, itemStack: ItemStack, stat: Stat, value: Double): Boolean

    /**
     * Takes the tracker of [stat] off [itemStack], as the tracker menu does. Fires no event.
     *
     * @return The tracker, carrying the stat's value, or null when [itemStack] does not track a loaded [stat]
     * or the tracker is built into the item, as with the `tracker:<id>` item lookup argument.
     */
    fun removeTracker(itemStack: ItemStack, stat: Stat): ItemStack?
}
