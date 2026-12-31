package wiki.ecohub.stattrackers.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

/** `/stattrackers set`: sets a tracked stat on the target's held item, never below 0. */
internal fun CommandBuilder<CommandSender>.setCommand(services: CommandServices) = subcommand(
    name = "set",
    permission = "stattrackers.command.set"
) {
    executes {
        changeTrackedStat(services) { player, item, stat, amount ->
            val clampedAmount = amount.coerceAtLeast(0.0)
            services.items.setStatValue(item, stat, clampedAmount)

            reply("set-success", "stat" to stat.name, "value" to clampedAmount, "player" to player.name)
        }
    }

    completes {
        services.arguments.tabCompleteTarget(sender, args)
    }
}

/** `/stattrackers add`: adds to a tracked stat on the target's held item, never below 0. */
internal fun CommandBuilder<CommandSender>.addCommand(services: CommandServices) =
    changeByCommand(services, name = "add", sign = 1.0)

/** `/stattrackers subtract`: takes from a tracked stat on the target's held item, never below 0. */
internal fun CommandBuilder<CommandSender>.subtractCommand(services: CommandServices) =
    changeByCommand(services, name = "subtract", sign = -1.0)

private fun CommandBuilder<CommandSender>.changeByCommand(
    services: CommandServices,
    name: String,
    sign: Double
) = subcommand(
    name = name,
    permission = "stattrackers.command.$name"
) {
    executes {
        changeTrackedStat(services) { player, item, stat, amount ->
            val newValue = (services.items.statValue(item, stat) + sign * amount).coerceAtLeast(0.0)
            services.items.setStatValue(item, stat, newValue)

            reply(
                "$name-success",
                "stat" to stat.name,
                "amount" to amount,
                "new" to newValue,
                "player" to player.name
            )
        }
    }

    completes {
        services.arguments.tabCompleteTarget(sender, args)
    }
}
