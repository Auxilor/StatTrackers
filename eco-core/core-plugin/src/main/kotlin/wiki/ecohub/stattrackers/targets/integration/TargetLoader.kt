package wiki.ecohub.stattrackers.targets.integration

import wiki.ecohub.stattrackers.core.error.LoadContext
import wiki.ecohub.stattrackers.core.error.LoadReport
import wiki.ecohub.stattrackers.targets.service.StatTarget
import wiki.ecohub.stattrackers.targets.service.TargetService
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.rules.holder.slot.SlotTypes

/** Reads `targets.yml` into the [TargetService]. */
class TargetLoader(
    private val plugin: EcoPlugin,
    private val targetsYml: TargetsYml,
    private val targets: TargetService,
    private val report: LoadReport
) {
    fun reload() {
        val context = LoadContext(ViolationContext(plugin, "targets.yml"), report)

        val loaded = targetsYml.getSubsections("targets").mapNotNull { load(it, context) }
        targets.reload(loaded)
        report.recordLoaded("targets", loaded.size)
    }

    private fun load(config: Config, context: LoadContext): StatTarget? {
        val id = config.getString("id")
        val slotName = config.getString("slot")
        val slot = SlotTypes[slotName]

        if (slot == null) {
            val options = SlotTypes.values().map { it.id }.filterNot { option -> option.all { it.isDigit() } }
            context.violation(
                param = "targets.$id.slot",
                message = "Skipping target $id: invalid slot $slotName, options are $options"
            )
            return null
        }

        return StatTarget(
            id = id,
            slotType = slot,
            items = config.getStrings("items").map { Items.lookup(it) }.filterNot { it is EmptyTestableItem }
        )
    }
}
