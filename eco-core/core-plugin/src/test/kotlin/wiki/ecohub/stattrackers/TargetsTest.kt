package wiki.ecohub.stattrackers

import wiki.ecohub.stattrackers.core.error.LoadReport
import wiki.ecohub.stattrackers.targets.integration.TargetLoader
import wiki.ecohub.stattrackers.targets.integration.TargetsYml
import wiki.ecohub.stattrackers.targets.service.TargetService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.Material
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin

class TargetsTest {
    private val report = LoadReport().apply { quiet = true }

    @Test
    fun `bad slot skips the target`() {
        val sword = mockk<Config> {
            every { getString("id") } returns "sword"
            every { getString("slot") } returns "nope"
        }
        val targetsYml = mockk<TargetsYml> { every { getSubsections("targets") } returns listOf(sword) }
        val targets = TargetService()

        TargetLoader(mockk<EcoPlugin>(relaxed = true), targetsYml, targets, report).reload()

        assertNull(targets.find("sword"))
        assertEquals("Loaded 0 targets (1 violation - see above)", report.summary())
    }

    @Test
    fun `targets of an item`() {
        val item = fakeItem()
        val targets = TargetService()
        targets.reload(listOf(target("sword", item), target("axe")))

        assertEquals(listOf("sword"), targets.targetsOf(item).map { it.id })
        assertEquals(setOf("sword", "axe"), targets.all().map { it.id }.toSet())
    }

    @Test
    fun `only single items track`() {
        val single = fakeItem()
        val stacked = fakeItem(amount = 2)
        val air = fakeItem(type = Material.AIR)
        val targets = TargetService()
        targets.reload(listOf(target("sword", single, stacked, air)))

        assertTrue(targets.canTrackStats(single))
        assertFalse(targets.canTrackStats(stacked))
        assertFalse(targets.canTrackStats(air))
        assertFalse(targets.canTrackStats(fakeItem()))
    }
}
