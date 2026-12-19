package wiki.ecohub.stattrackers.core.api

import wiki.ecohub.stattrackers.api.StatTrackersApi
import wiki.ecohub.stattrackers.api.item.StatItemsManager
import wiki.ecohub.stattrackers.api.menu.StatTrackerMenusManager
import wiki.ecohub.stattrackers.api.stat.StatsManager
import wiki.ecohub.stattrackers.api.tracker.StatTrackersManager

/** The API, as registered with the services manager. */
class StatTrackersServices(
    override val stats: StatsManager,
    override val items: StatItemsManager,
    override val trackers: StatTrackersManager,
    override val menus: StatTrackerMenusManager
) : StatTrackersApi
