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
        item?.let { tracked(it.fast().persistentDataContainer) }.orEmpty()

    /** The stats [item] tracks, in the order their trackers were applied. */
    fun statsToTrack(item: ItemStack?): List<Stat> =
        item?.let { toTrack(it.fast().persistentDataContainer) }.orEmpty()

    /** Makes [item] track [stats]: values of other stats are dropped, new stats start at 0. */
    fun setStatsToTrack(item: ItemStack, stats: Collection<Stat>) {
        val container = item.fast().persistentDataContainer
        writeTracked(container, tracked(container).filter { it.stat in stats })

        val tracked = tracked(container)
        for (stat in stats.filter { stat -> tracked.none { it.stat == stat } }) {
            put(container, TrackedStat(stat, 0.0))
        }

        codec.writeStatsToTrack(container, stats)
    }

    fun statValue(item: ItemStack?, stat: Stat): Double =
        trackedStats(item).firstOrNull { it.stat == stat }?.value ?: 0.0

    fun setStatValue(item: ItemStack, stat: Stat, value: Double) {
        put(item.fast().persistentDataContainer, TrackedStat(stat, value))
    }

    /** Adds [amount] to [stat] on [item], only if [item] tracks it. */
    fun incrementIfTracked(item: ItemStack, stat: Stat, amount: Double) {
        val container = item.fast().persistentDataContainer

        if (stat !in toTrack(container)) {
            return
        }

        val tracked = tracked(container)
        val current = tracked.firstOrNull { it.stat == stat }?.value ?: 0.0
        writeTracked(container, tracked.filter { it.stat != stat } + TrackedStat(stat, current + amount))
    }

    private fun toTrack(container: PersistentDataContainer): List<Stat> {
        codec.migrateLegacy(container)
        return codec.readStatsToTrack(container)
    }

    private fun tracked(container: PersistentDataContainer): List<TrackedStat> {
        codec.migrateLegacy(container)
        return codec.readTracked(container)
    }

    private fun writeTracked(container: PersistentDataContainer, tracked: Collection<TrackedStat>) {
        codec.migrateLegacy(container)
        codec.writeTracked(container, tracked.distinctBy { it.stat })
    }

    private fun put(container: PersistentDataContainer, trackedStat: TrackedStat) {
        writeTracked(container, tracked(container).filter { it.stat != trackedStat.stat } + trackedStat)
    }
}
