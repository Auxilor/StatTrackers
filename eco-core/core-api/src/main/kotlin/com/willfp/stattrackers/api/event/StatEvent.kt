package com.willfp.stattrackers.api.event

import com.willfp.stattrackers.api.stat.Stat

/** An event about one stat. */
interface StatEvent {
    val stat: Stat
}
