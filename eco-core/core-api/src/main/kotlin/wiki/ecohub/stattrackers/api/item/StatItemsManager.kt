package wiki.ecohub.stattrackers.api.item

import wiki.ecohub.stattrackers.api.stat.Stat
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** The stats items track and their values. */
interface StatItemsManager {
    /** If [itemStack] is a single item of a target, which `/stattrackers` and the stat commands need. */
    fun canTrackStats(itemStack: ItemStack): Boolean

    /** The stats [itemStack] tracks, in the order their trackers were applied. */
    fun getStatsToTrack(itemStack: ItemStack): List<Stat>

    /**
     * Makes [itemStack] track exactly [stats], as closing the tracker menu does, with no checks or events.
     * Values of stats no longer tracked are dropped, new stats start at 0.
     *
     * @return False, with nothing changed, when one of [stats] is not loaded.
     */
    fun setStatsToTrack(itemStack: ItemStack, stats: List<Stat>): Boolean

    /** Each tracked stat on [itemStack] and its value, as `/stattrackers stats` lists them. */
    fun getStatValues(itemStack: ItemStack): Map<Stat, Double>

    /** The value of [stat] on [itemStack]; 0 when it is not tracked. */
    fun getStatValue(itemStack: ItemStack, stat: Stat): Double

    /**
     * Sets [stat] on [itemStack] to [value], never below 0, as `/stattrackers set` does. Fires no event.
     *
     * @return False, with nothing changed, when the stat is not loaded or [itemStack] does not track it.
     */
    fun setStatValue(itemStack: ItemStack, stat: Stat, value: Double): Boolean

    /**
     * Adds [amount] to [stat] on [itemStack], never below 0, as `/stattrackers add` does, or
     * `/stattrackers subtract` with a negative [amount]. Fires no event.
     *
     * @return False, with nothing changed, when the stat is not loaded or [itemStack] does not track it.
     */
    fun addStatValue(itemStack: ItemStack, stat: Stat, amount: Double): Boolean

    /**
     * Adds [amount] to [stat] on each item [player] has in the stat's target slots that tracks it, as the
     * stat's counters do. Fires `ItemStatIncreaseEvent` for each item. Runs on the caller's thread.
     */
    fun increaseStat(player: Player, stat: Stat, amount: Double)
}
