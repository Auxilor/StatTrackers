package wiki.ecohub.stattrackers

import wiki.ecohub.stattrackers.core.error.LoadReport
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class LoadReportTest {
    @Test
    fun `report counts and resets`() {
        val report = LoadReport()
        report.recordLoaded("targets", 19)
        report.recordLoaded("stats", 18)
        report.recordViolation()

        assertEquals("Loaded 19 targets, 18 stats (1 violation - see above)", report.summary())
        report.reset()
        assertEquals("Loaded nothing", report.summary())
    }
}
