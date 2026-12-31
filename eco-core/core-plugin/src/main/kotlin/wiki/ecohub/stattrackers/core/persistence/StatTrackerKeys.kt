package wiki.ecohub.stattrackers.core.persistence

import org.bukkit.NamespacedKey
import wiki.ecohub.core.platform.namespacedKeyOf

private const val NAMESPACE = "stattrackers"

/** Every key StatTrackers writes or registers, in one place. */
object StatTrackerKeys {
    /** The tracked stats on an item, each an id and a value. */
    val trackedStats: NamespacedKey = namespacedKeyOf(namespace = NAMESPACE, key = "tracked_stats")

    /** The stats an item tracks, in the order their trackers were applied. */
    val statsToTrack: NamespacedKey = namespacedKeyOf(namespace = NAMESPACE, key = "stats_to_track")

    /** The stat id inside one tracked stat. */
    val statId: NamespacedKey = namespacedKeyOf(namespace = NAMESPACE, key = "stat_id")

    /** The value inside one tracked stat. */
    val statValue: NamespacedKey = namespacedKeyOf(namespace = NAMESPACE, key = "stat_value")

    /** Marks a stat to track as built into the item, so its tracker cannot be taken off. */
    val builtIn: NamespacedKey = namespacedKeyOf(namespace = NAMESPACE, key = "stat_built_in")

    /** The id of the stat a tracker item is for. */
    val tracker: NamespacedKey = namespacedKeyOf(namespace = NAMESPACE, key = "stat_tracker")

    /** The value a tracker carries after being taken off an item. */
    val trackerValue: NamespacedKey = namespacedKeyOf(namespace = NAMESPACE, key = "stat_tracker_value")

    /** The single stat id of items tracked before trackers could be stacked. */
    val legacyActive: NamespacedKey = namespacedKeyOf(namespace = NAMESPACE, key = "active")

    /** The custom item and recipe id of a stat's tracker. */
    fun trackerItem(stat: String): NamespacedKey = namespacedKeyOf(namespace = NAMESPACE, key = stat)
}
