package com.willfp.stattrackers.core.api

import com.willfp.stattrackers.api.StatTrackersApi
import com.willfp.stattrackers.api.item.StatItemsManager
import com.willfp.stattrackers.api.menu.StatTrackerMenusManager
import com.willfp.stattrackers.api.stat.StatsManager
import com.willfp.stattrackers.api.tracker.StatTrackersManager

/** The API, as registered with the services manager. */
class StatTrackersServices(
    override val stats: StatsManager,
    override val items: StatItemsManager,
    override val trackers: StatTrackersManager,
    override val menus: StatTrackerMenusManager
) : StatTrackersApi
