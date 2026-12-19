package wiki.ecohub.stattrackers.stats.service

import wiki.ecohub.stattrackers.api.stat.Stat as ApiStat
import wiki.ecohub.stattrackers.api.stat.StatTracker
import wiki.ecohub.stattrackers.targets.service.StatTarget
import org.bukkit.inventory.ItemStack
import wiki.ecohub.rules.counter.Counter

/** A stat loaded from `stats/<id>.yml`. */
class Stat(
    override val id: String,
    override val name: String,
    override val display: String,
    override val targets: List<StatTarget>,
    override val tracker: StatTracker,
    private val registrations: StatRegistrations
) : ApiStat {
    /** The tracker item `/stattrackers give` hands out and the menu shows. */
    val trackerItem: ItemStack
        get() = registrations.trackerItem

    /** The `counters`, bound while the stat is loaded. */
    val counters: List<Counter>
        get() = registrations.counters

    /** If one of the stat's targets has [itemStack]. */
    fun canPutOn(itemStack: ItemStack): Boolean = targets.any { it.matches(itemStack) }

    override fun equals(other: Any?): Boolean = other is Stat && other.id == id

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "Stat(id='$id')"
}
