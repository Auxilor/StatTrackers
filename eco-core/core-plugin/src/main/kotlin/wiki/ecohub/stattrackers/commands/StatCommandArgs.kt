package wiki.ecohub.stattrackers.commands

import wiki.ecohub.stattrackers.stats.service.StatItemStore
import wiki.ecohub.stattrackers.stats.service.StatService
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.isReachable

private val AMOUNT_COMPLETIONS = listOf("1", "5", "10", "25", "50", "100")

/** The optional leading `[player]` of the stat commands, and their completions. */
class StatCommandArgs(
    private val stats: StatService,
    private val items: StatItemStore
) {
    sealed interface TargetResult {
        data class Success(
            val player: Player,
            val remainingArgs: List<String>
        ) : TargetResult

        data class Failure(val errorKey: String) : TargetResult
    }

    /**
     * Resolves an optional leading `[player]` from [args] against [sender].
     * The target's mainhand item is always used.
     *
     * - If the first token isn't a known stat id, it's treated as a player name.
     * - Otherwise the target is [sender] (which must be a player).
     */
    fun resolveTarget(sender: CommandSender, args: List<String>): TargetResult {
        val named = args.firstOrNull()?.takeIf { stats.find(it) == null }

        return when {
            named != null -> Bukkit.getPlayer(named)?.let { TargetResult.Success(it, args.drop(1)) }
                ?: TargetResult.Failure("invalid-player")

            sender is Player -> TargetResult.Success(sender, args)
            else -> TargetResult.Failure("not-player")
        }
    }

    /**
     * Suggests completions for the token currently being typed, given the
     * already-committed tokens preceding it (`args` minus the last element).
     *
     * Stages: `[player] <stat> <amount>`. Stat suggestions are limited to
     * the stats actually tracked on the resolved target's mainhand item.
     */
    fun tabCompleteTarget(sender: CommandSender, args: List<String>): List<String> {
        val committed = args.dropLast(1)
        val index = if (committed.isNotEmpty() && stats.find(committed.first()) == null) 1 else 0
        val remainingCount = committed.size - index

        val target = (resolveTarget(sender, committed.take(index)) as? TargetResult.Success)?.player
        val item = target?.takeIf { it.isReachable() }?.run { inventory.itemInMainHand }

        return when {
            committed.isNotEmpty() && remainingCount > 1 -> emptyList()
            remainingCount == 1 -> amountCompletions(item, committed[index])
            committed.isEmpty() -> Bukkit.getOnlinePlayers().map { it.name } + statIds(item)
            else -> statIds(item)
        }
    }

    private fun amountCompletions(item: ItemStack?, statId: String): List<String> {
        val stat = stats.find(statId)

        return when {
            stat == null -> emptyList()
            item == null -> AMOUNT_COMPLETIONS
            else -> listOf(items.statValue(item, stat).toString()) + AMOUNT_COMPLETIONS
        }
    }

    private fun statIds(item: ItemStack?): List<String> =
        (item?.let { items.statsToTrack(it) } ?: stats.all()).map { it.id }
}
