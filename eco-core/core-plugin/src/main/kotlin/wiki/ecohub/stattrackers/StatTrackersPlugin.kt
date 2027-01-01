package wiki.ecohub.stattrackers

import wiki.ecohub.stattrackers.api.StatTrackersApi
import wiki.ecohub.stattrackers.commands.CommandServices
import wiki.ecohub.stattrackers.commands.statTrackersCommand
import wiki.ecohub.stattrackers.core.api.StatTrackersServices
import wiki.ecohub.stattrackers.core.error.LoadReport
import wiki.ecohub.stattrackers.core.event.BukkitEventDispatcher
import wiki.ecohub.stattrackers.core.registry.CategoryOptions
import wiki.ecohub.stattrackers.core.registry.ConfigDrivenRegistry
import wiki.ecohub.stattrackers.stats.integration.StatDisplaySettings
import wiki.ecohub.stattrackers.stats.integration.StatLoader
import wiki.ecohub.stattrackers.stats.integration.TrackerArgParser
import wiki.ecohub.stattrackers.stats.service.Stat
import wiki.ecohub.stattrackers.stats.service.StatCatalogueService
import wiki.ecohub.stattrackers.stats.service.StatItemStore
import wiki.ecohub.stattrackers.stats.service.StatItemsService
import wiki.ecohub.stattrackers.stats.service.StatService
import wiki.ecohub.stattrackers.stats.service.StatTrackingService
import wiki.ecohub.stattrackers.stats.service.TrackedStatCodec
import wiki.ecohub.stattrackers.stats.service.TrackerItemStore
import wiki.ecohub.stattrackers.stats.ui.StatTrackersDisplay
import wiki.ecohub.stattrackers.targets.integration.TargetLoader
import wiki.ecohub.stattrackers.targets.integration.TargetsYml
import wiki.ecohub.stattrackers.targets.service.TargetService
import wiki.ecohub.stattrackers.trackers.service.TrackerItemsService
import wiki.ecohub.stattrackers.trackers.service.TrackerService
import wiki.ecohub.stattrackers.trackers.ui.HeldItemGuard
import wiki.ecohub.stattrackers.trackers.ui.TrackerMenu
import org.bukkit.event.Listener
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.Items
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.ui.display.DisplayModule

/** Composition root: wiring only. */
class StatTrackersPlugin : EcoPlugin() {
    private val report = LoadReport().apply { quiet = true }

    private val targets = TargetService()
    private val targetLoader = TargetLoader(this, TargetsYml(this), targets, report)

    private val statLoader = StatLoader(this, targets, ::trackerItemStore, ::statTracking)
    private val statRegistry: ConfigDrivenRegistry<Stat> = ConfigDrivenRegistry(
        id = "stat",
        directory = "stats",
        displayName = "stats",
        loader = statLoader,
        report = report,
        options = CategoryOptions(onBeforeReload = ::reloadTargetsFirst)
    )

    private val stats = StatService(statRegistry)
    private val itemStore = StatItemStore(TrackedStatCodec(stats))
    private val trackerStore = TrackerItemStore(stats)
    private val tracking = StatTrackingService(itemStore, BukkitEventDispatcher)
    private val trackers = TrackerService(itemStore, trackerStore, targets, BukkitEventDispatcher)
    private val menu = TrackerMenu(this, trackers, targets)

    override fun loadConfigCategories(): List<NativeConfigCategory> = listOf(statRegistry)

    override fun handleEnable() {
        Items.registerArgParser(TrackerArgParser(stats, itemStore))

        server.servicesManager.register(
            StatTrackersApi::class.java,
            StatTrackersServices(
                stats = StatCatalogueService(stats, targets),
                items = StatItemsService(stats, itemStore, targets, tracking),
                trackers = TrackerItemsService(stats, itemStore, trackerStore, targets, BukkitEventDispatcher),
                menus = menu
            ),
            this,
            ServicePriority.Normal
        )
    }

    override fun handleReload() {
        stats.all().forEach(statLoader::registerRecipe)
        menu.rebuild()

        if (!report.quiet) {
            logger.info(report.summary())
        }
        report.reset()
    }

    override fun handleAfterLoad() {
        report.quiet = false
    }

    override fun loadPluginCommands(): List<EcoCommand> = listOf(
        statTrackersCommand(CommandServices(stats, itemStore, targets, menu))
    )

    override fun loadListeners(): List<Listener> = listOf(HeldItemGuard(trackers))

    override fun loadDisplayModules(): List<DisplayModule> = listOf(
        StatTrackersDisplay(this, itemStore, trackerStore, StatDisplaySettings(this))
    )

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SingleLine("total_stats") { stats.all().size },
        EcoMetricsChart.SingleLine("total_stat_targets") { targets.all().size },
        EcoMetricsChart.SimplePie("discover_recipes") {
            if (configYml.getBool("discover-recipes")) "enabled" else "disabled"
        },
        EcoMetricsChart.SimplePie("display_at_top") {
            if (configYml.getBool("display-at-top")) "top" else "bottom"
        }
    )

    private fun trackerItemStore(): TrackerItemStore = trackerStore

    private fun statTracking(): StatTrackingService = tracking

    private fun reloadTargetsFirst() {
        for (stat in stats.all()) {
            statLoader.unload(stat)
        }

        targetLoader.reload()
    }
}
