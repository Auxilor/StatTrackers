package wiki.ecohub.stattrackers.stats.service

import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataContainer
import wiki.ecohub.game.item.fast

/** The stats an item tracks and their values. */
class StatItemStore(
    private val codec: TrackedStatCodec
) {
    /** The tracked stats on [item], after moving an old single-stat item to the current layout. */
    fun trackedStats(item: ItemStack?): List<TrackedStat> =
        item?.let { codec.readTracked(it.fast().persistentDataContainer) }.orEmpty()

    /** The stats [item] tracks, in the order their trackers were applied. */
    fun statsToTrack(item: ItemStack?): List<Stat> =
        item?.let { codec.readStatsToTrack(it.fast().persistentDataContainer) }.orEmpty()

    /** The stats [item] tracks whose trackers can be taken off, in the order they were applied. */
    fun removableStats(item: ItemStack?): List<Stat> =
        item?.let { stack ->
            val container = stack.fast().persistentDataContainer
            codec.readStatsToTrack(container) - codec.readBuiltIn(container)
        }.orEmpty()

    /**
     * Makes [item] track [stats]: values of other stats are dropped, new stats start at 0. Stats built
     * into the item stay built in.
     */
    fun setStatsToTrack(item: ItemStack, stats: Collection<Stat>) {
        val container = item.fast().persistentDataContainer
        writeToTrack(container, stats, codec.readBuiltIn(container))
    }

    /** Makes [item] track [stat] too, with a tracker that can only be taken off when [removable]. */
    fun addStatToTrack(item: ItemStack, stat: Stat, removable: Boolean) {
        val container = item.fast().persistentDataContainer
        val stats = codec.readStatsToTrack(container)
        val builtIn = codec.readBuiltIn(container)

        writeToTrack(
            container = container,
            stats = if (stat in stats) stats else stats + stat,
            builtIn = if (removable) builtIn - stat else builtIn + stat
        )
    }

    private fun writeToTrack(container: PersistentDataContainer, stats: Collection<Stat>, builtIn: Set<Stat>) {
        writeTracked(container, codec.readTracked(container).filter { it.stat in stats })

        val tracked = codec.readTracked(container)
        for (stat in stats.filter { stat -> tracked.none { it.stat == stat } }) {
            put(container, TrackedStat(stat, 0.0))
        }

        codec.writeStatsToTrack(container, stats, builtIn)
    }

    fun statValue(item: ItemStack?, stat: Stat): Double =
        trackedStats(item).firstOrNull { it.stat == stat }?.value ?: 0.0

    fun setStatValue(item: ItemStack, stat: Stat, value: Double) {
        put(item.fast().persistentDataContainer, TrackedStat(stat, value))
    }

    /** Adds [amount] to [stat] on [item], only if [item] tracks it. */
    fun incrementIfTracked(item: ItemStack, stat: Stat, amount: Double) {
        val container = item.fast().persistentDataContainer

        if (stat !in codec.readStatsToTrack(container)) {
            return
        }

        val tracked = codec.readTracked(container)
        val current = tracked.firstOrNull { it.stat == stat }?.value ?: 0.0
        writeTracked(container, tracked.filter { it.stat != stat } + TrackedStat(stat, current + amount))
    }

    private fun writeTracked(container: PersistentDataContainer, tracked: Collection<TrackedStat>) {
        codec.migrateLegacy(container)
        codec.writeTracked(container, tracked.distinctBy { it.stat })
    }

    private fun put(container: PersistentDataContainer, trackedStat: TrackedStat) {
        writeTracked(container, codec.readTracked(container).filter { it.stat != trackedStat.stat } + trackedStat)
    }
}
