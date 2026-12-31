package wiki.ecohub.stattrackers

import wiki.ecohub.stattrackers.core.persistence.StatTrackerKeys
import wiki.ecohub.stattrackers.stats.service.StatItemStore
import wiki.ecohub.stattrackers.stats.service.TrackedStatCodec
import wiki.ecohub.stattrackers.stats.service.TrackerItemStore
import wiki.ecohub.stattrackers.targets.service.TargetService
import wiki.ecohub.stattrackers.trackers.service.TrackerService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.PlayerInventory
import org.bukkit.persistence.PersistentDataType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import wiki.ecohub.game.item.fast
import java.util.UUID

class TrackerServiceTest {
    private val sword = fakeItem()
    private val swords = target("sword", sword)
    private val kills = stat("kills", targets = listOf(swords))
    private val blocks = stat("blocks")
    private val stats = statServiceOf(kills, blocks)
    private val itemStore = StatItemStore(TrackedStatCodec(stats))
    private val trackerStore = TrackerItemStore(stats)
    private val targets = TargetService().apply { reload(listOf(swords)) }
    private val events = RecordingEvents()
    private val service = TrackerService(itemStore, trackerStore, targets, events)

    private var held: ItemStack = sword
    private val player = mockk<Player> {
        every { uniqueId } returns UUID(0, 1)
        every { inventory } returns mockk<PlayerInventory> {
            every { itemInMainHand } answers { held }
            every { heldItemSlot } returns 0
        }
    }

    private fun trackerOf(id: String, value: Double = 0.0): ItemStack = fakeItem().also { tracker ->
        tracker.fast().persistentDataContainer.set(StatTrackerKeys.tracker, PersistentDataType.STRING, id)
        trackerStore.setTrackerValue(tracker, value)
    }

    @Test
    fun `tracker goes on the item`() {
        service.open(player, shown = 9)
        assertNotNull(service.session(player.uniqueId))

        val changes = service.close(player, listOf(trackerOf("kills", 4.0)))

        assertEquals(listOf(kills), itemStore.statsToTrack(sword))
        assertEquals(4.0, itemStore.statValue(sword, kills))
        assertEquals(emptyList<ItemStack>(), changes.returned)
        assertNull(service.session(player.uniqueId))
    }

    @Test
    fun `wrong item rejects tracker`() {
        val tracker = trackerOf("blocks")
        service.open(player, shown = 9)

        val changes = service.close(player, listOf(tracker))

        assertSame(tracker, changes.rejected.single())
        assertSame(tracker, changes.returned.single())
        assertEquals(emptyList<Any>(), itemStore.statsToTrack(sword))
    }

    @Test
    fun `built in tracker stays on`() {
        itemStore.addStatToTrack(sword, kills, removable = false)
        itemStore.setStatValue(sword, kills, 5.0)
        val tracker = trackerOf("kills", 9.0)
        service.open(player, shown = 9)

        val changes = service.close(player, listOf(tracker))

        assertSame(tracker, changes.returned.single())
        assertEquals(listOf(kills), itemStore.statsToTrack(sword))
        assertEquals(emptyList<Any>(), itemStore.removableStats(sword))
        assertEquals(5.0, itemStore.statValue(sword, kills))
    }

    @Test
    fun `changed item keeps no tracker`() {
        itemStore.addStatToTrack(sword, kills, removable = false)
        val tracker = trackerOf("kills")
        service.open(player, shown = 9)
        held = fakeItem()

        assertSame(tracker, service.close(player, listOf(tracker)).returned.single())
    }

    @Test
    fun `changed item returns new only`() {
        itemStore.setStatsToTrack(sword, listOf(kills))
        service.open(player, shown = 9)
        held = fakeItem()

        val changes = service.close(player, listOf(trackerOf("kills"), trackerOf("blocks")))

        assertEquals(listOf("blocks"), changes.returned.map { trackerStore.statOf(it)?.id })
    }
}
