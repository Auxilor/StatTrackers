package wiki.ecohub.stattrackers.stats.integration

import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.stattrackers.api.stat.StatTracker
import wiki.ecohub.stattrackers.api.stat.TrackerRecipe
import wiki.ecohub.stattrackers.core.error.LoadContext
import wiki.ecohub.stattrackers.core.persistence.StatTrackerKeys
import wiki.ecohub.stattrackers.core.registry.ConfigLoader
import wiki.ecohub.stattrackers.stats.service.Stat
import wiki.ecohub.stattrackers.stats.service.StatRegistrations
import wiki.ecohub.stattrackers.stats.service.StatTrackingService
import wiki.ecohub.stattrackers.stats.service.TrackerItemStore
import wiki.ecohub.stattrackers.targets.service.StatTarget
import wiki.ecohub.stattrackers.targets.service.TargetService
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.lookup.MaterialTestableItem
import wiki.ecohub.modules.recipe.crafting.Recipes
import wiki.ecohub.rules.counter.Counters
import wiki.ecohub.ui.display.Display

/**
 * Reads a stat from `stats/`, registers its tracker's custom item, and binds its counters.
 */
class StatLoader(
    private val plugin: EcoPlugin,
    private val targets: TargetService,
    private val trackerStore: () -> TrackerItemStore,
    private val tracking: () -> StatTrackingService
) : ConfigLoader<Stat> {
    override fun load(id: String, config: Config, context: LoadContext): Stat {
        val stat = Stat(
            id = id,
            name = config.getFormattedString("tracker.name"),
            display = config.getFormattedString("display"),
            targets = config.getStrings("applicable-to").mapNotNull { target(it, context) },
            tracker = settings(config),
            registrations = StatRegistrations(
                trackerItem = trackerItem(id, config, context),
                counters = config.getSubsections("counters").mapNotNull {
                    Counters.compile(it, context.violationContext.with("counters"))
                }
            )
        )

        @LookupKey("stattrackers:<id>")
        CustomItem(StatTrackerKeys.trackerItem(id), { trackerStore().statOf(it) == stat }, stat.trackerItem).register()

        val accumulator = StatAccumulator(plugin, stat, tracking())
        for (counter in stat.counters) {
            counter.bind(accumulator)
        }

        return stat
    }

    /**
     * Registers the recipe of [stat]'s tracker. Called once every stat is loaded, as an ingredient can
     * need the tracker of any stat.
     */
    fun registerRecipe(stat: Stat) {
        val recipe = stat.tracker.recipe

        if (stat.tracker.craftable && recipe.ingredients.isNotEmpty()) {
            Recipes.createAndRegisterRecipe(
                plugin,
                stat.id,
                stat.trackerItem,
                recipe.ingredients,
                recipe.permission,
                recipe.shapeless
            )
        }
    }

    /** Takes back what [load] and [registerRecipe] registered for [stat], before the stats reload. */
    fun unload(stat: Stat) {
        for (counter in stat.counters) {
            counter.unbind()
        }

        Recipes.unregister(StatTrackerKeys.trackerItem(stat.id))
    }

    private fun target(id: String, context: LoadContext): StatTarget? =
        targets.find(id) ?: context.unknown(param = "applicable-to", value = id, known = targets.all().map { it.id })

    private fun settings(config: Config): StatTracker = StatTracker(
        item = config.getString("tracker.item"),
        name = config.getString("tracker.name"),
        lore = config.getStrings("tracker.lore"),
        craftable = config.getBool("tracker.craftable"),
        recipe = TrackerRecipe(
            ingredients = config.getStrings("tracker.recipe"),
            permission = config.getStringOrNull("tracker.recipe-permission"),
            shapeless = config.getBool("tracker.shapeless")
        )
    )

    @Suppress("DEPRECATION")
    private fun trackerItem(id: String, config: Config, context: LoadContext): ItemStack {
        val lookup = config.getString("tracker.item")
        val item = Items.lookup(lookup).takeUnless { it is EmptyTestableItem }
            ?: MaterialTestableItem(Material.COMPASS).also {
                context.violation(param = "tracker.item", message = "Invalid tracker item $lookup, using compass")
            }

        return ItemStackBuilder(item)
            .addLoreLines(config.getStrings("tracker.lore").map { Display.PREFIX + it })
            .setDisplayName(config.getString("tracker.name"))
            .writeMetaKey(StatTrackerKeys.tracker, PersistentDataType.STRING, id)
            .build()
    }
}
