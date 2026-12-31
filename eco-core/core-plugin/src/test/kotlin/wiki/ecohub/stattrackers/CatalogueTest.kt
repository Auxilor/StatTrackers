package wiki.ecohub.stattrackers

import wiki.ecohub.stattrackers.api.stat.StatsManager
import wiki.ecohub.stattrackers.stats.service.StatCatalogueService
import wiki.ecohub.stattrackers.targets.service.TargetService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class CatalogueTest {
    private val item = fakeItem()
    private val sword = target("sword", item)
    private val kills = stat("kills", targets = listOf(sword))
    private val catalogue: StatsManager = StatCatalogueService(
        statServiceOf(kills),
        TargetService().apply { reload(listOf(sword, target("axe"))) }
    )

    @Test
    fun `stats are listed`() {
        assertEquals(listOf(kills), catalogue.getStats().toList())
        assertSame(kills, catalogue.getStat("kills"))
        assertNull(catalogue.getStat("gone"))
        assertEquals(listOf(sword), kills.targets)
    }

    @Test
    fun `targets are listed`() {
        assertEquals(setOf("sword", "axe"), catalogue.getTargets().map { it.id }.toSet())
        assertSame(sword, catalogue.getTarget("sword"))
        assertEquals(listOf(sword), catalogue.getTargetsOf(item))
    }
}
