package wiki.ecohub.stattrackers

import wiki.ecohub.stattrackers.api.stat.StatTracker
import wiki.ecohub.stattrackers.api.stat.TrackerRecipe
import wiki.ecohub.stattrackers.core.event.EventDispatcher
import wiki.ecohub.stattrackers.core.registry.ConfigDrivenRegistry
import wiki.ecohub.stattrackers.stats.service.Stat
import wiki.ecohub.stattrackers.stats.service.StatRegistrations
import wiki.ecohub.stattrackers.stats.service.StatService
import wiki.ecohub.stattrackers.targets.service.StatTarget
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import org.bukkit.NamespacedKey
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.core.platform.safeNamespacedKeyOf
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.holder.slot.SlotType
import java.util.concurrent.CopyOnWriteArrayList

/** Lets `StatTrackerKeys` build keys without a running eco. */
fun offlineKeys() {
    mockkStatic("wiki.ecohub.core.platform.NamespacedKeyUtilsExtensions")
    every { namespacedKeyOf(any<String>(), any<String>()) } answers {
        NamespacedKey(firstArg<String>(), secondArg<String>())
    }
    every { safeNamespacedKeyOf(any()) } answers { NamespacedKey.fromString(firstArg<String>()) }
}

/** A target in [slot] whose items are exactly [matching]. */
fun target(id: String, vararg matching: ItemStack, slot: SlotType = mockk()): StatTarget = StatTarget(
    id = id,
    slotType = slot,
    items = listOf(
        mockk<TestableItem> {
            every { matches(any()) } answers { matching.any { stack -> stack === firstArg<Any?>() } }
        }
    )
)

/** A stat for [targets], whose tracker is [tracker]. */
fun stat(
    id: String = "kills",
    targets: List<StatTarget> = emptyList(),
    tracker: ItemStack = mockk(relaxed = true)
): Stat = Stat(
    id = id,
    name = id.uppercase(),
    display = "&b$id: %value%",
    targets = targets,
    tracker = StatTracker(
        item = "compass",
        name = "&e$id",
        lore = emptyList(),
        craftable = false,
        recipe = TrackerRecipe(ingredients = emptyList(), permission = null, shapeless = false)
    ),
    registrations = StatRegistrations(trackerItem = tracker, counters = emptyList())
)

fun statServiceOf(vararg stats: Stat): StatService = StatService(
    mockk<ConfigDrivenRegistry<Stat>> {
        every { all() } returns stats.toList()
        every { find(any()) } answers { stats.firstOrNull { stat -> stat.id == firstArg<String?>() } }
    }
)

/** Records every event and cancels those [cancel] picks. */
class RecordingEvents(private val cancel: (Event) -> Boolean = { false }) : EventDispatcher {
    val fired = CopyOnWriteArrayList<Event>()

    override fun dispatch(event: Event): Boolean {
        fired += event

        if (cancel(event) && event is Cancellable) {
            event.isCancelled = true
        }

        return event !is Cancellable || !event.isCancelled
    }
}
