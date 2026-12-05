package com.willfp.stattrackers.core.api

import com.willfp.stattrackers.api.StatTrackersApi
import com.willfp.stattrackers.api.stat.StatsManager

/** The API, as registered with the services manager. */
class StatTrackersServices(
    override val stats: StatsManager
) : StatTrackersApi
