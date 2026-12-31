package wiki.ecohub.stattrackers.api.event

import wiki.ecohub.stattrackers.api.stat.Stat

/** An event about one stat. */
interface StatEvent {
    /** The stat. */
    val stat: Stat
}
