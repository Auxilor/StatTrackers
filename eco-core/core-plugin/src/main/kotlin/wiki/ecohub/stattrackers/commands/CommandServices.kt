package wiki.ecohub.stattrackers.commands

import wiki.ecohub.stattrackers.stats.service.StatItemStore
import wiki.ecohub.stattrackers.stats.service.StatService
import wiki.ecohub.stattrackers.targets.service.TargetService
import wiki.ecohub.stattrackers.trackers.ui.TrackerMenu

/** What the commands call. */
class CommandServices(
    val stats: StatService,
    val items: StatItemStore,
    val targets: TargetService,
    val menu: TrackerMenu
) {
    val arguments = StatCommandArgs(stats, items)
}
