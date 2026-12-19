package wiki.ecohub.stattrackers.stats.service

import wiki.ecohub.stattrackers.api.stat.StatsManager
import wiki.ecohub.stattrackers.targets.service.StatTarget
import wiki.ecohub.stattrackers.targets.service.TargetService
import org.bukkit.inventory.ItemStack

/** The loaded stats and targets, for the API. */
class StatCatalogueService(
    private val stats: StatService,
    private val targets: TargetService
) : StatsManager {
    override fun getStats(): Collection<Stat> = stats.all()

    override fun getStat(id: String): Stat? = stats.find(id)

    override fun getTargets(): Collection<StatTarget> = targets.all()

    override fun getTarget(id: String): StatTarget? = targets.find(id)

    override fun getTargetsOf(itemStack: ItemStack): List<StatTarget> = targets.targetsOf(itemStack)
}
