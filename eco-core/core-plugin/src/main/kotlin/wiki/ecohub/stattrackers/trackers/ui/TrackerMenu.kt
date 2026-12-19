package wiki.ecohub.stattrackers.trackers.ui

import wiki.ecohub.stattrackers.api.menu.StatTrackerMenusManager
import wiki.ecohub.stattrackers.targets.service.TargetService
import wiki.ecohub.stattrackers.trackers.service.TrackerService
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.giveOrDrop
import wiki.ecohub.game.item.fast
import wiki.ecohub.modules.menus.helper.getGUIRows
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.helper.setMask
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.SlotArea
import wiki.ecohub.modules.menus.slot.getSlotArea

private const val COLUMNS = 9

/** The `/stattrackers` menu: the held item's trackers, to take off or put on. */
class TrackerMenu(
    private val plugin: EcoPlugin,
    private val trackers: TrackerService,
    private val targets: TargetService
) : StatTrackerMenusManager {
    @Volatile
    private var menu: Menu? = null

    @Volatile
    private var areaSize = 0

    override fun openTrackerMenu(player: Player): Boolean {
        val trackable = targets.canTrackStats(player.inventory.itemInMainHand)

        if (trackable) {
            open(player)
        }

        return trackable
    }

    /** Opens the menu for the item [player] holds. */
    fun open(player: Player) {
        val built = menu ?: return
        trackers.open(player, areaSize)
        built.open(player)
    }

    /** Builds the menu again from config.yml `gui`. */
    fun rebuild() {
        val config = plugin.configYml.getSubsection("gui")
        val rows = config.getGUIRows()
        val area = if (config.has("tracker-area")) config.getSlotArea("tracker-area") else SlotArea(1, 1, rows, COLUMNS)

        areaSize = area.size

        menu = menu(rows) {
            setTitle(config.getFormattedString("title"))
            setMask(config)

            for (row in area.row until area.row + area.rows) {
                for (column in area.column until area.column + area.columns) {
                    val index = (row - area.row) * area.columns + (column - area.column)

                    setSlot(row, column, slot({ player, _ -> trackers.shownTracker(player, index) }) {
                        setCaptive(true)
                    })
                }
            }

            onClose { event, closed ->
                val player = event.player as Player
                close(player, closed.getCaptiveItems(player))
            }
        }
    }

    private fun close(player: Player, captive: List<ItemStack>) {
        val changes = trackers.close(player, captive)

        for (tracker in changes.rejected) {
            player.sendMessage(
                plugin.langYml.getMessage("cannot-apply")
                    .replace(oldValue = "%tracker%", newValue = tracker.fast().getDisplayName())
            )
        }

        player.giveOrDrop(changes.returned)
    }
}
