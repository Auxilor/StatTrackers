package com.willfp.stattrackers.commands

import com.willfp.stattrackers.stats.service.StatItemStore
import com.willfp.stattrackers.stats.service.StatService
import com.willfp.stattrackers.targets.service.TargetService
import com.willfp.stattrackers.trackers.ui.TrackerMenu

/** What the commands call. */
class CommandServices(
    val stats: StatService,
    val items: StatItemStore,
    val targets: TargetService,
    val menu: TrackerMenu
) {
    val arguments = StatCommandArgs(stats, items)
}
