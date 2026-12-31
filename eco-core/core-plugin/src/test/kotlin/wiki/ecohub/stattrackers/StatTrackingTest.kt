package wiki.ecohub.stattrackers

import wiki.ecohub.stattrackers.stats.service.StatItemStore
import wiki.ecohub.stattrackers.stats.service.StatTrackingService
import wiki.ecohub.stattrackers.stats.service.TrackedStatCodec
import io.mockk.every
import io.mockk.mockk
import org.bukkit.entity.Player
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import wiki.ecohub.rules.holder.slot.SlotType

class StatTrackingTest {
    @Test
    fun `counts reach tracked items`() {
        val tracking = fakeItem()
        val untracked = fakeItem()
        val player = mockk<Player>()
        val hand = mockk<SlotType> { every { getItems(player) } returns listOf(tracking, untracked, tracking) }
        val kills = stat(
            id = "kills",
            targets = listOf(
                target("sword", tracking, untracked, slot = hand),
                target("axe", tracking, slot = hand)
            )
        )
        val store = StatItemStore(TrackedStatCodec(statServiceOf(kills)))
        store.setStatsToTrack(tracking, listOf(kills))

        StatTrackingService(store, RecordingEvents()).record(player, kills, 2.0)

        assertEquals(2.0, store.statValue(tracking, kills))
        assertEquals(0.0, store.statValue(untracked, kills))
    }

    @Test
    fun `other slots do not count`() {
        val sword = fakeItem()
        val player = mockk<Player>()
        val hand = mockk<SlotType> { every { getItems(player) } returns emptyList() }
        val offhand = mockk<SlotType> { every { getItems(player) } returns listOf(sword) }
        val kills = stat(
            id = "kills",
            targets = listOf(target("sword", sword, slot = hand), target("shell", slot = offhand))
        )
        val store = StatItemStore(TrackedStatCodec(statServiceOf(kills)))
        store.setStatsToTrack(sword, listOf(kills))

        StatTrackingService(store, RecordingEvents()).record(player, kills, 2.0)

        assertEquals(0.0, store.statValue(sword, kills))
    }
}
