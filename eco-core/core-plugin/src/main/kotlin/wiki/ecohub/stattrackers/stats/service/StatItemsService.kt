package wiki.ecohub.stattrackers.stats.service

import wiki.ecohub.stattrackers.api.item.StatItemsManager
import wiki.ecohub.stattrackers.api.stat.Stat as ApiStat
import wiki.ecohub.stattrackers.targets.service.TargetService
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** The stats items track and their values, for the API. */
class StatItemsService(
    private val stats: StatService,
    private val itemStore: StatItemStore,
    private val targets: TargetService,
    private val tracking: StatTrackingService
) : StatItemsManager {
    override fun canTrackStats(itemStack: ItemStack): Boolean = targets.canTrackStats(itemStack)

    override fun getStatsToTrack(itemStack: ItemStack): List<Stat> = itemStore.statsToTrack(itemStack)

    override fun setStatsToTrack(itemStack: ItemStack, stats: List<ApiStat>): Boolean {
        val loaded = stats.mapNotNull { this.stats.loaded(it) }
        val settable = loaded.size == stats.size

        if (settable) {
            itemStore.setStatsToTrack(itemStack, loaded)
        }

        return settable
    }

    override fun getStatValues(itemStack: ItemStack): Map<ApiStat, Double> =
        itemStore.trackedStats(itemStack).associate { it.stat to it.value }

    override fun getStatValue(itemStack: ItemStack, stat: ApiStat): Double =
        stats.loaded(stat)?.let { itemStore.statValue(itemStack, it) } ?: 0.0

    override fun setStatValue(itemStack: ItemStack, stat: ApiStat, value: Double): Boolean {
        val tracked = trackedOn(itemStack, stat)
        tracked?.let { itemStore.setStatValue(itemStack, it, value.coerceAtLeast(0.0)) }
        return tracked != null
    }

    override fun addStatValue(itemStack: ItemStack, stat: ApiStat, amount: Double): Boolean {
        val tracked = trackedOn(itemStack, stat)
        tracked?.let {
            itemStore.setStatValue(itemStack, it, (itemStore.statValue(itemStack, it) + amount).coerceAtLeast(0.0))
        }
        return tracked != null
    }

    override fun increaseStat(player: Player, stat: ApiStat, amount: Double) {
        stats.loaded(stat)?.let { tracking.record(player, it, amount) }
    }

    private fun trackedOn(itemStack: ItemStack, stat: ApiStat): Stat? =
        stats.loaded(stat)?.takeIf { it in itemStore.statsToTrack(itemStack) }
}
