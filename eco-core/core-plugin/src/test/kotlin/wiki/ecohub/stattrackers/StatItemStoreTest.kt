package wiki.ecohub.stattrackers

import wiki.ecohub.stattrackers.core.persistence.StatTrackerKeys
import wiki.ecohub.stattrackers.stats.service.StatItemStore
import wiki.ecohub.stattrackers.stats.service.TrackedStat
import wiki.ecohub.stattrackers.stats.service.TrackedStatCodec
import org.bukkit.NamespacedKey
import org.bukkit.persistence.PersistentDataType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.game.item.fast

class StatItemStoreTest {
    private val kills = stat("kills")
    private val blocks = stat("blocks")
    private val store = StatItemStore(TrackedStatCodec(statServiceOf(kills, blocks)))

    @Test
    fun `new stats start at zero`() {
        val item = fakeItem()

        store.setStatsToTrack(item, listOf(kills, blocks))

        assertEquals(listOf(kills, blocks), store.statsToTrack(item))
        assertEquals(listOf(TrackedStat(kills, 0.0), TrackedStat(blocks, 0.0)), store.trackedStats(item))
    }

    @Test
    fun `untracking drops the value`() {
        val item = fakeItem()
        store.setStatsToTrack(item, listOf(kills, blocks))
        store.setStatValue(item, kills, 5.0)
        store.setStatValue(item, blocks, 3.0)

        store.setStatsToTrack(item, listOf(blocks))

        assertEquals(listOf(TrackedStat(blocks, 3.0)), store.trackedStats(item))
        assertEquals(0.0, store.statValue(item, kills))
    }

    @Test
    fun `increment needs tracking`() {
        val item = fakeItem()
        store.setStatsToTrack(item, listOf(kills))

        store.incrementIfTracked(item, kills, 2.5)
        store.incrementIfTracked(item, kills, 1.0)
        store.incrementIfTracked(item, blocks, 4.0)

        assertEquals(3.5, store.statValue(item, kills))
        assertEquals(0.0, store.statValue(item, blocks))
    }

    @Test
    fun `legacy items are migrated`() {
        val item = fakeItem()
        val container = item.fast().persistentDataContainer
        val legacyKey = NamespacedKey("stattrackers", "kills")
        container.set(StatTrackerKeys.legacyActive, PersistentDataType.STRING, "stattrackers:kills")
        container.set(legacyKey, PersistentDataType.DOUBLE, 7.0)

        assertEquals(listOf(TrackedStat(kills, 7.0)), store.trackedStats(item))
        assertEquals(listOf(kills), store.statsToTrack(item))
        assertTrue(container.get(StatTrackerKeys.legacyActive, PersistentDataType.STRING) == null)
    }
}
