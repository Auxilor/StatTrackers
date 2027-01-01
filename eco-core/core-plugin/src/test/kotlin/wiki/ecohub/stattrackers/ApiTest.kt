package wiki.ecohub.stattrackers

import wiki.ecohub.stattrackers.api.event.ItemStatIncreaseEvent
import wiki.ecohub.stattrackers.api.event.StatTrackerApplyEvent
import wiki.ecohub.stattrackers.core.persistence.StatTrackerKeys
import wiki.ecohub.stattrackers.stats.service.StatItemStore
import wiki.ecohub.stattrackers.stats.service.StatItemsService
import wiki.ecohub.stattrackers.stats.service.StatTrackingService
import wiki.ecohub.stattrackers.stats.service.TrackedStatCodec
import wiki.ecohub.stattrackers.stats.service.TrackerItemStore
import wiki.ecohub.stattrackers.targets.service.TargetService
import wiki.ecohub.stattrackers.trackers.service.TrackerItemsService
import wiki.ecohub.stattrackers.trackers.service.TrackerService
import wiki.ecohub.stattrackers.trackers.ui.TrackerMenu
import io.mockk.every
import io.mockk.mockk
import org.bukkit.entity.Player
import org.bukkit.persistence.PersistentDataType
import org.bukkit.inventory.PlayerInventory
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.fast
import wiki.ecohub.rules.holder.slot.SlotType
import java.util.UUID

class ApiTest {
    private val sword = fakeItem()
    private val trackerItem = fakeItem()
    private val player = mockk<Player>()
    private val hand = mockk<SlotType> { every { getItems(player) } returns listOf(sword) }
    private val swords = target("sword", sword, slot = hand)
    private val kills = stat("kills", targets = listOf(swords), tracker = trackerItem)
    private val blocks = stat("blocks")
    private val stats = statServiceOf(kills, blocks)
    private val itemStore = StatItemStore(TrackedStatCodec(stats))
    private val trackerStore = TrackerItemStore(stats)
    private val targets = TargetService().apply { reload(listOf(swords)) }

    init {
        trackerItem.fast().persistentDataContainer.set(StatTrackerKeys.tracker, PersistentDataType.STRING, "kills")
        every { trackerItem.clone() } returns trackerItem
    }

    private fun items(events: RecordingEvents = RecordingEvents()) =
        StatItemsService(stats, itemStore, targets, StatTrackingService(itemStore, events))

    private fun trackers(events: RecordingEvents = RecordingEvents()) =
        TrackerItemsService(stats, itemStore, trackerStore, targets, events)

    @Test
    fun `items track loaded stats`() {
        val items = items()

        assertTrue(items.canTrackStats(sword))
        assertFalse(items.setStatsToTrack(sword, listOf(kills, stat("gone"))))
        assertTrue(items.setStatsToTrack(sword, listOf(kills)))
        assertEquals(listOf(kills), items.getStatsToTrack(sword))
        assertEquals(mapOf(kills to 0.0), items.getStatValues(sword))
    }

    @Test
    fun `values never go below zero`() {
        val items = items()
        items.setStatsToTrack(sword, listOf(kills))

        assertTrue(items.setStatValue(sword, kills, 5.0))
        assertTrue(items.addStatValue(sword, kills, -8.0))
        assertEquals(0.0, items.getStatValue(sword, kills))
        assertFalse(items.setStatValue(sword, blocks, 1.0))
        assertFalse(items.addStatValue(sword, blocks, 1.0))
    }

    @Test
    fun `increase fires the event`() {
        val events = RecordingEvents()
        val items = items(events)
        items.setStatsToTrack(sword, listOf(kills))

        items.increaseStat(player, kills, 3.0)

        assertEquals(3.0, items.getStatValue(sword, kills))
        assertEquals(3.0, (events.fired.single() as ItemStatIncreaseEvent).amount)
    }

    @Test
    fun `cancelled increase adds none`() {
        val items = items(RecordingEvents { true })
        items.setStatsToTrack(sword, listOf(kills))

        items.increaseStat(player, kills, 3.0)

        assertEquals(0.0, items.getStatValue(sword, kills))
    }

    @Test
    fun `trackers are made and read`() {
        val trackers = trackers()

        val tracker = trackers.createTracker(kills)!!
        trackers.setTrackerValue(tracker, 2.0)

        assertNull(trackers.createTracker(stat("gone")))
        assertSame(kills, trackers.getTrackerStat(tracker))
        assertEquals(2.0, trackers.getTrackerValue(tracker))
    }

    @Test
    fun `apply fires the event`() {
        val events = RecordingEvents()

        assertTrue(trackers(events).applyTracker(player, sword, kills, 4.0))
        assertEquals(4.0, itemStore.statValue(sword, kills))
        assertSame(kills, (events.fired.single() as StatTrackerApplyEvent).stat)
        assertFalse(trackers(events).applyTracker(player, sword, kills, 1.0))
        assertFalse(trackers(events).applyTracker(player, sword, blocks, 1.0))
    }

    @Test
    fun `cancelled apply keeps item`() {
        assertFalse(trackers(RecordingEvents { true }).applyTracker(player, sword, kills, 4.0))
        assertEquals(emptyList<Any>(), itemStore.statsToTrack(sword))
    }

    @Test
    fun `remove gives the tracker back`() {
        itemStore.setStatsToTrack(sword, listOf(kills))
        itemStore.setStatValue(sword, kills, 6.0)

        val tracker = trackers().removeTracker(sword, kills)

        assertSame(trackerItem, tracker)
        assertEquals(6.0, trackerStore.trackerValue(trackerItem))
        assertEquals(emptyList<Any>(), itemStore.statsToTrack(sword))
        assertNull(trackers().removeTracker(sword, kills))
    }

    @Test
    fun `built in tracker stays on`() {
        itemStore.addStatToTrack(sword, kills, removable = false)

        assertNull(trackers().removeTracker(sword, kills))
        assertEquals(listOf(kills), itemStore.statsToTrack(sword))
    }

    @Test
    fun `menu needs a trackable item`() {
        val holding = mockk<Player> {
            every { inventory } returns mockk<PlayerInventory> { every { itemInMainHand } returns fakeItem() }
        }
        val service = TrackerService(itemStore, trackerStore, targets, RecordingEvents())
        val menu = TrackerMenu(mockk<EcoPlugin>(), service, targets)

        assertFalse(menu.openTrackerMenu(holding))
    }

    @Test
    fun `menu apply fires the event`() {
        val events = RecordingEvents { true }
        val service = TrackerService(itemStore, trackerStore, targets, events)
        val holding = mockk<Player> {
            every { uniqueId } returns UUID(0, 2)
            every { inventory } returns mockk<PlayerInventory> {
                every { itemInMainHand } returns sword
                every { heldItemSlot } returns 0
            }
        }

        service.open(holding, shown = 9)
        val changes = service.close(holding, listOf(trackerItem))

        assertTrue(events.fired.single() is StatTrackerApplyEvent)
        assertSame(trackerItem, changes.returned.single())
        assertEquals(emptyList<Any>(), itemStore.statsToTrack(sword))
    }
}
