package wiki.ecohub.stattrackers.api.menu

import org.bukkit.entity.Player

/** Opens the tracker menu for players. */
interface StatTrackerMenusManager {
    /**
     * The tracker menu for the item [player] holds, as `/stattrackers` opens.
     *
     * @return False, with no menu opened, when the held item cannot track stats.
     */
    fun openTrackerMenu(player: Player): Boolean
}
