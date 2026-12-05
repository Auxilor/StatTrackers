package com.willfp.stattrackers.commands

import org.bukkit.entity.Player
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * The GUI needs a player; the subcommands can also run from the console.
 */
internal fun EcoPlugin.statTrackersCommand(services: CommandServices) = command(
    name = "stattrackers",
    permission = "stattrackers.command.stattrackers"
) {
    reloadSubcommand(
        "stattrackers.command.reload",
        "count" to { services.stats.all().size }
    )
    giveCommand(services)
    statsCommand(services)
    setCommand(services)
    addCommand(services)
    subtractCommand(services)

    executes {
        val player = sender as? Player ?: fail("not-player")

        if (!services.targets.canTrackStats(player.inventory.itemInMainHand)) {
            fail("item-cannot-have-trackers")
        }

        services.menu.open(player)
    }
}
