package wiki.ecohub.stattrackers.stats.integration

import wiki.ecohub.stattrackers.stats.service.StatItemStore
import wiki.ecohub.stattrackers.stats.service.StatService
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.lookup.LookupArgParser
import wiki.ecohub.game.lookup.LookupArg
import java.util.function.Predicate

private const val ARGUMENT = "tracker"
private const val REMOVABLE = "removable"

/** The `tracker:<id>` and `tracker:<id>:removable` item lookup arguments, one for each tracker. */
@LookupArg(
    usage = "tracker:<id>:[removable]",
    description = "Adds a stat tracker. Players can only take it off with :removable.",
    example = "diamond_sword tracker:mobs_killed"
)
class TrackerArgParser(
    private val stats: StatService,
    private val itemStore: StatItemStore
) : LookupArgParser {
    override fun parseArguments(
        args: Array<out String>,
        item: ItemStack
    ): Predicate<ItemStack>? {
        val removableByStat = args.asSequence()
            .map { it.lowercase().split(":") }
            .filter { it.size > 1 && it[0] == ARGUMENT }
            .mapNotNull { parts -> stats.find(parts[1])?.let { it to (parts.getOrNull(2) == REMOVABLE) } }
            .toMap()

        if (removableByStat.isEmpty()) {
            return null
        }

        for ((stat, removable) in removableByStat) {
            itemStore.addStatToTrack(item, stat, removable)
        }

        return Predicate { test -> itemStore.statsToTrack(test).containsAll(removableByStat.keys) }
    }

    override fun serializeBack(item: ItemStack): String? {
        val removable = itemStore.removableStats(item)

        return itemStore.statsToTrack(item)
            .joinToString(" ") { if (it in removable) "$ARGUMENT:${it.id}:$REMOVABLE" else "$ARGUMENT:${it.id}" }
            .ifEmpty { null }
    }

    /** A lookup string has no stat values, so it only keeps trackers that are still at 0. */
    override fun isKeptBy(original: ItemStack, resolved: ItemStack): Boolean =
        itemStore.trackedStats(original).toSet() == itemStore.trackedStats(resolved).toSet()
}
