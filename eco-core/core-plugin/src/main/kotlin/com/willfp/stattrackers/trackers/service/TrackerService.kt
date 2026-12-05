package com.willfp.stattrackers.trackers.service

import com.willfp.stattrackers.stats.service.Stat
import com.willfp.stattrackers.stats.service.StatItemStore
import com.willfp.stattrackers.stats.service.TrackerItemStore
import com.willfp.stattrackers.targets.service.TargetService
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** Taking trackers off and putting trackers on the held item, through the tracker menu. */
class TrackerService(
    private val itemStore: StatItemStore,
    private val trackerStore: TrackerItemStore,
    private val targets: TargetService
) {
    private val sessions = ConcurrentHashMap<UUID, HeldItemSession>()

    /** Remembers the item [player] holds as the menu opens, with [shown] trackers in its area. */
    fun open(player: Player, shown: Int) {
        val itemInHand = player.inventory.itemInMainHand
        val stats = itemStore.statsToTrack(itemInHand)

        sessions[player.uniqueId] = HeldItemSession(
            slot = player.inventory.heldItemSlot,
            type = itemInHand.type,
            stats = stats.toSet(),
            hiddenStats = stats.drop(shown).toSet(),
            shownValues = stats.associateWith { itemStore.statValue(itemInHand, it) }
        )
    }

    /** The open session of the player with [uuid], if their tracker menu is open. */
    fun session(uuid: UUID): HeldItemSession? = sessions[uuid]

    /** The tracker shown at [index] of the menu's tracker area, carrying its value; air when there is none. */
    fun shownTracker(player: Player, index: Int): ItemStack {
        val itemInHand = player.inventory.itemInMainHand
        val stat = itemStore.statsToTrack(itemInHand).getOrNull(index) ?: return ItemStack(Material.AIR)

        return stat.tracker.clone().also { tracker ->
            val value = itemStore.statValue(itemInHand, stat)
            if (value != 0.0) {
                trackerStore.setTrackerValue(tracker, value)
            }
        }
    }

    /**
     * Ends the session of [player]: puts the trackers in [captive] on the held item and works out
     * what to give back. When the held item changed, gives back only trackers that were not on it.
     */
    fun close(player: Player, captive: List<ItemStack>): TrackerChanges {
        val session = sessions.remove(player.uniqueId)

        if (session == null || !session.matches(player)) {
            val stats = session?.stats.orEmpty()
            return TrackerChanges(
                returned = captive.filter { trackerStore.statOf(it) !in stats },
                rejected = emptyList()
            )
        }

        return apply(session, player.inventory.itemInMainHand, captive)
    }

    private fun apply(session: HeldItemSession, itemInHand: ItemStack, captive: List<ItemStack>): TrackerChanges {
        val toApply = linkedSetOf<Stat>()
        val carriedValues = mutableMapOf<Stat, Double>()
        val returned = mutableListOf<ItemStack>()
        val rejected = mutableListOf<ItemStack>()

        for (tracker in captive) {
            val stat = trackerStore.statOf(tracker)

            when {
                stat == null || stat in toApply || stat in session.hiddenStats -> {
                    returned += tracker
                }

                !stat.canPutOn(itemInHand) -> {
                    rejected += tracker
                    returned += tracker
                }

                else -> {
                    if (tracker.amount > 1) {
                        returned += tracker.clone().apply { amount -= 1 }
                    }
                    toApply += stat
                    val value = trackerStore.trackerValue(tracker)
                    if (session.shownValues[stat] != value) {
                        carriedValues[stat] = value
                    }
                }
            }
        }

        itemStore.setStatsToTrack(itemInHand, toApply + session.hiddenStats)

        for ((stat, value) in carriedValues) {
            itemStore.setStatValue(itemInHand, stat, value)
        }

        return TrackerChanges(returned = returned, rejected = rejected)
    }

    private fun HeldItemSession.matches(player: Player): Boolean {
        val itemInHand = player.inventory.itemInMainHand

        return player.inventory.heldItemSlot == slot &&
            itemInHand.type == type &&
            targets.canTrackStats(itemInHand) &&
            itemStore.statsToTrack(itemInHand).toSet() == stats
    }
}
