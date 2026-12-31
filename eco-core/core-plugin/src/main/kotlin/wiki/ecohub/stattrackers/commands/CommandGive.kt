package wiki.ecohub.stattrackers.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.game.entity.player.giveOrDrop
import wiki.ecohub.game.entity.runOwned

internal fun CommandBuilder<CommandSender>.giveCommand(services: CommandServices) = subcommand(
    name = "give",
    permission = "stattrackers.command.give"
) {
    executes {
        val receiver = player(0, "needs-player")
        val statId = argument(1, "needs-stat")

        val stat = services.stats.find(statId) ?: fail("invalid-stat")

        receiver.runOwned(plugin) {
            receiver.giveOrDrop(stat.trackerItem)

            reply("give-success", "stat" to stat.name, "recipient" to receiver.name)
        }
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> services.stats.all().map { it.id }
            else -> emptyList()
        }
    }
}
