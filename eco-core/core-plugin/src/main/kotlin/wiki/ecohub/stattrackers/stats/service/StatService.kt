package wiki.ecohub.stattrackers.stats.service

import wiki.ecohub.stattrackers.api.stat.Stat as ApiStat
import wiki.ecohub.stattrackers.core.registry.ConfigDrivenRegistry

/** The loaded stats. */
class StatService(
    private val registry: ConfigDrivenRegistry<Stat>
) {
    fun all(): Collection<Stat> = registry.all()

    fun find(id: String?): Stat? = registry.find(id)

    /** The loaded stat with the id of [stat], which may be one from before a reload. */
    fun loaded(stat: ApiStat): Stat? = find(stat.id)
}
