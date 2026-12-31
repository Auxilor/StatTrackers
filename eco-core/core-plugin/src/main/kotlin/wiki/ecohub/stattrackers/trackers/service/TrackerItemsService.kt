package wiki.ecohub.stattrackers.trackers.service

import wiki.ecohub.stattrackers.api.event.StatTrackerApplyEvent
import wiki.ecohub.stattrackers.api.stat.Stat as ApiStat
import wiki.ecohub.stattrackers.api.tracker.StatTrackersManager
import wiki.ecohub.stattrackers.core.event.EventDispatcher
import wiki.ecohub.stattrackers.stats.service.Stat
import wiki.ecohub.stattrackers.stats.service.StatItemStore
import wiki.ecohub.stattrackers.stats.service.StatService
import wiki.ecohub.stattrackers.stats.service.TrackerItemStore
import wiki.ecohub.stattrackers.targets.service.TargetService
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** Tracker items, and putting trackers on and taking them off items, for the API. */
class TrackerItemsService(
    private val stats: StatService,
    private val itemStore: StatItemStore,
    private val trackerStore: TrackerItemStore,
    private val targets: TargetService,
    private val events: EventDispatcher
) : StatTrackersManager {
    override fun getTrackerStat(itemStack: ItemStack): Stat? = trackerStore.statOf(itemStack)

    override fun createTracker(stat: ApiStat): ItemStack? =
        stats.loaded(stat)?.let { trackerStore.createTracker(it, 0.0) }

    override fun getTrackerValue(itemStack: ItemStack): Double = trackerStore.trackerValue(itemStack)

    override fun setTrackerValue(itemStack: ItemStack, value: Double) {
        trackerStore.setTrackerValue(itemStack, value)
    }

    override fun applyTracker(player: Player, itemStack: ItemStack, stat: ApiStat, value: Double): Boolean {
        val tracked = itemStore.statsToTrack(itemStack)
        val loaded = stats.loaded(stat)?.takeIf {
            targets.canTrackStats(itemStack) && it !in tracked && it.canPutOn(itemStack)
        }
        val applied = loaded != null && events.dispatch(StatTrackerApplyEvent(player, itemStack, loaded))

        if (applied) {
            itemStore.setStatsToTrack(itemStack, tracked + loaded)
            itemStore.setStatValue(itemStack, loaded, value)
        }

        return applied
    }

    override fun removeTracker(itemStack: ItemStack, stat: ApiStat): ItemStack? {
        val tracked = itemStore.statsToTrack(itemStack)
        val loaded = stats.loaded(stat)?.takeIf { it in tracked } ?: return null
        val tracker = trackerStore.createTracker(loaded, itemStore.statValue(itemStack, loaded))

        itemStore.setStatsToTrack(itemStack, tracked - loaded)
        return tracker
    }
}
