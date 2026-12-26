package wiki.ecohub.stattrackers.stats.ui

import wiki.ecohub.stattrackers.stats.integration.StatDisplaySettings
import wiki.ecohub.stattrackers.stats.service.StatItemStore
import wiki.ecohub.stattrackers.stats.service.TrackerItemStore
import org.bukkit.NamespacedKey
import org.bukkit.Registry
import org.bukkit.inventory.ItemFlag
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.fast
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.ui.display.Display
import wiki.ecohub.ui.display.DisplayContext
import wiki.ecohub.ui.display.DisplayModule
import wiki.ecohub.ui.display.DisplayPriority
import wiki.ecohub.ui.text.toComponent

/** Shows tracked stats in the lore of tracked items, and tracker items as their stat's tracker. */
@Suppress("DEPRECATION")
class StatTrackersDisplay(
    plugin: EcoPlugin,
    private val itemStore: StatItemStore,
    private val trackerStore: TrackerItemStore,
    private val settings: StatDisplaySettings
) : DisplayModule(plugin, DisplayPriority.HIGH) {
    override fun display(context: DisplayContext) {
        if (!displayTrackedItem(context)) {
            displayTracker(context)
        }
    }

    private fun displayTracker(context: DisplayContext) {
        val itemStack = context.getItemStack()
        val stat = trackerStore.statOf(itemStack)
        val trackerMeta = stat?.run { trackerItem.itemMeta }
        val meta = itemStack.itemMeta

        if (stat == null || trackerMeta == null || meta == null) {
            return
        }

        meta.setDisplayName(trackerMeta.displayName)
        if (trackerMeta.hasCustomModelData()) {
            meta.setCustomModelData(trackerMeta.customModelData)
        }

        Registry.ENCHANTMENT.get(NamespacedKey.minecraft("smite"))?.let { meta.addEnchant(it, 1, true) }
        meta.addItemFlags(ItemFlag.HIDE_ENCHANTS)
        itemStack.itemMeta = meta

        context.getLore().prepend(stat.trackerItem.fast().getLoreComponents().map { Display.stripDisplayMarker(it) })
    }

    private fun displayTrackedItem(context: DisplayContext): Boolean {
        val stats = itemStore.trackedStats(context.getItemStack())

        if (stats.isEmpty()) {
            return false
        }

        val statLore = stats.map {
            it.stat.display.replace(oldValue = "%value%", newValue = NumberUtils.format(it.value)).toComponent()
        }

        if (settings.displayAtTop) {
            context.getLore().prepend(statLore)
        } else {
            context.getLore().append(statLore)
        }

        return true
    }
}
