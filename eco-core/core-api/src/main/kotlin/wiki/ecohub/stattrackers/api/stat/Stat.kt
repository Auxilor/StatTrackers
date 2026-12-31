package wiki.ecohub.stattrackers.api.stat

/** A stat loaded from `stats/<id>.yml`. */
interface Stat {
    /** The ID, taken from the file name. */
    val id: String

    /** `tracker.name`, formatted: the stat's name in messages. */
    val name: String

    /** The `display`, formatted: the lore line on tracked items, with `%value%` unfilled. */
    val display: String

    /** The `applicable-to` targets: the items the stat's tracker can be applied to. */
    val targets: List<StatTarget>

    /** The `tracker` section: the item that adds the stat to items. */
    val tracker: StatTracker
}
