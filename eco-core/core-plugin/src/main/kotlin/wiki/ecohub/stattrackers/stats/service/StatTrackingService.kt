package wiki.ecohub.stattrackers.stats.service

import wiki.ecohub.stattrackers.api.event.ItemStatIncreaseEvent
import wiki.ecohub.stattrackers.core.event.EventDispatcher
import org.bukkit.entity.Player

/** Adds what a stat's counters count to the items that track it. */
class StatTrackingService(
    private val itemStore: StatItemStore,
    private val events: EventDispatcher
) {
    /**
     * Adds [count] to [stat] on each distinct item that tracks it and that [player] has in the slot of a
     * target of the stat the item belongs to, firing [ItemStatIncreaseEvent] for each.
     */
    fun record(player: Player, stat: Stat, count: Double) {
        val items = stat.targets
            .asSequence()
            .flatMap { target -> target.slotType.getItems(player).filter { target.matches(it) } }
            .filter { stat in itemStore.statsToTrack(it) }
            .distinct()
            .toList()

        for (item in items) {
            val event = ItemStatIncreaseEvent(player, item, stat, count)

            if (events.dispatch(event)) {
                itemStore.incrementIfTracked(item, stat, event.amount)
            }
        }
    }
}
