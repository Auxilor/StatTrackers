package wiki.ecohub.stattrackers.stats.service

import wiki.ecohub.stattrackers.core.persistence.StatTrackerKeys
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.core.platform.safeNamespacedKeyOf

/** Reads and writes the tracked stats and the stats to track in an item's data. */
class TrackedStatCodec(
    private val stats: StatService
) {
    /** The tracked stats, after moving an old single-stat item to the current layout. */
    fun readTracked(container: PersistentDataContainer): List<TrackedStat> {
        migrateLegacy(container)
        return container.get(StatTrackerKeys.trackedStats, PersistentDataType.TAG_CONTAINER_ARRAY)
            ?.mapNotNull { it?.let(::toTrackedStat) }
            .orEmpty()
    }

    fun writeTracked(container: PersistentDataContainer, tracked: Collection<TrackedStat>) {
        container.set(
            StatTrackerKeys.trackedStats,
            PersistentDataType.TAG_CONTAINER_ARRAY,
            tracked.map { toTag(container, it.stat.id, it.value) }.toTypedArray()
        )
    }

    /** The stats to track, after moving an old single-stat item to the current layout. */
    fun readStatsToTrack(container: PersistentDataContainer): List<Stat> {
        migrateLegacy(container)
        return statsToTrackTags(container).mapNotNull(::statOf)
    }

    /** The stats to track whose trackers are built into the item. */
    fun readBuiltIn(container: PersistentDataContainer): Set<Stat> =
        statsToTrackTags(container)
            .filter { it.has(StatTrackerKeys.builtIn, PersistentDataType.BYTE) }
            .mapNotNull(::statOf)
            .toSet()

    /** Writes [statsToTrack], marking those in [builtIn] as built into the item. */
    fun writeStatsToTrack(
        container: PersistentDataContainer,
        statsToTrack: Collection<Stat>,
        builtIn: Set<Stat>
    ) {
        container.set(
            StatTrackerKeys.statsToTrack,
            PersistentDataType.TAG_CONTAINER_ARRAY,
            statsToTrack.map { stat ->
                toTag(container, stat.id, null).apply {
                    if (stat in builtIn) {
                        set(StatTrackerKeys.builtIn, PersistentDataType.BYTE, 1)
                    }
                }
            }.toTypedArray()
        )
    }

    /**
     * Moves the single stat of an item tracked before trackers could be stacked into the current
     * layout. Removes the old keys first, so reading the data again inside does not repeat it.
     */
    fun migrateLegacy(container: PersistentDataContainer) {
        val key = container.get(StatTrackerKeys.legacyActive, PersistentDataType.STRING)?.let(::safeNamespacedKeyOf)
        val stat = key?.let { stats.find(it.key) }
        val value = key?.let { container.get(it, PersistentDataType.DOUBLE) }

        if (key == null || stat == null || value == null) {
            return
        }

        container.remove(StatTrackerKeys.legacyActive)
        container.remove(key)

        writeTracked(container, listOf(TrackedStat(stat, value)))
        writeStatsToTrack(container, listOf(stat), builtIn = emptySet())
    }

    private fun statsToTrackTags(container: PersistentDataContainer): List<PersistentDataContainer> =
        container.get(StatTrackerKeys.statsToTrack, PersistentDataType.TAG_CONTAINER_ARRAY)
            ?.filterNotNull()
            .orEmpty()

    private fun statOf(tag: PersistentDataContainer): Stat? =
        stats.find(tag.get(StatTrackerKeys.statId, PersistentDataType.STRING))

    private fun toTrackedStat(tag: PersistentDataContainer): TrackedStat? {
        val stat = statOf(tag)
        val value = tag.get(StatTrackerKeys.statValue, PersistentDataType.DOUBLE)
        return if (stat != null && value != null) TrackedStat(stat, value) else null
    }

    private fun toTag(container: PersistentDataContainer, id: String, value: Double?): PersistentDataContainer {
        val tag = container.adapterContext.newPersistentDataContainer()
        tag.set(StatTrackerKeys.statId, PersistentDataType.STRING, id)

        if (value != null) {
            tag.set(StatTrackerKeys.statValue, PersistentDataType.DOUBLE, value)
        }

        return tag
    }
}
