package wiki.ecohub.stattrackers.stats.service

import wiki.ecohub.stattrackers.core.persistence.StatTrackerKeys
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.game.item.fast

/** Which stat a tracker item is for, and the value it carries. */
class TrackerItemStore(
    private val stats: StatService
) {
    /** The stat [item] is the tracker of, or null when it is not the tracker of a loaded stat. */
    fun statOf(item: ItemStack?): Stat? = item?.let {
        stats.find(it.fast().persistentDataContainer.get(StatTrackerKeys.tracker, PersistentDataType.STRING))
    }

    /** The value a tracker carries after being taken off an item, restored when it is applied again. */
    fun trackerValue(item: ItemStack): Double =
        item.fast().persistentDataContainer.get(StatTrackerKeys.trackerValue, PersistentDataType.DOUBLE) ?: 0.0

    fun setTrackerValue(item: ItemStack, value: Double) {
        item.fast().persistentDataContainer.set(StatTrackerKeys.trackerValue, PersistentDataType.DOUBLE, value)
    }

    /** A new tracker of [stat], carrying [value] unless it is 0. */
    fun createTracker(stat: Stat, value: Double): ItemStack = stat.trackerItem.clone().also { tracker ->
        if (value != 0.0) {
            setTrackerValue(tracker, value)
        }
    }
}
