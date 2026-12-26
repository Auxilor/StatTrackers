package wiki.ecohub.stattrackers.stats.service

/** A stat's value on one item. */
data class TrackedStat(
    val stat: Stat,
    val value: Double
)
