package wiki.ecohub.stattrackers

import wiki.ecohub.stattrackers.stats.integration.TrackerArgParser
import wiki.ecohub.stattrackers.stats.service.StatItemStore
import wiki.ecohub.stattrackers.stats.service.TrackedStatCodec
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TrackerArgParserTest {
    private val kills = stat("kills")
    private val blocks = stat("blocks")
    private val stats = statServiceOf(kills, blocks)
    private val store = StatItemStore(TrackedStatCodec(stats))
    private val parser = TrackerArgParser(stats, store)

    @Test
    fun `trackers are built in`() {
        val item = fakeItem()

        parser.parseArguments(arrayOf("sharpness:5", "tracker:kills", "TRACKER:blocks:removable"), item)

        assertEquals(listOf(kills, blocks), store.statsToTrack(item))
        assertEquals(listOf(blocks), store.removableStats(item))
        assertEquals(0.0, store.statValue(item, kills))
        assertEquals("tracker:kills tracker:blocks:removable", parser.serializeBack(item))
    }

    @Test
    fun `unknown trackers are ignored`() {
        val item = fakeItem()

        assertNull(parser.parseArguments(arrayOf("tracker:gone", "tracker", "reforge:kills"), item))
        assertNull(parser.serializeBack(item))
    }

    @Test
    fun `test needs every tracker`() {
        val test = parser.parseArguments(arrayOf("tracker:kills", "tracker:blocks"), fakeItem())!!
        val item = fakeItem()
        store.setStatsToTrack(item, listOf(kills))

        assertFalse(test.test(item))
        store.setStatsToTrack(item, listOf(blocks, kills))
        assertTrue(test.test(item))
    }

    @Test
    fun `values are not kept`() {
        val original = fakeItem()
        val resolved = fakeItem()
        parser.parseArguments(arrayOf("tracker:kills"), original)
        parser.parseArguments(arrayOf("tracker:kills"), resolved)

        assertTrue(parser.isKeptBy(original, resolved))
        store.setStatValue(original, kills, 3.0)
        assertFalse(parser.isKeptBy(original, resolved))
    }
}
