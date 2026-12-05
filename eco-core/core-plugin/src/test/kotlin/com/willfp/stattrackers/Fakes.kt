package com.willfp.stattrackers

import com.willfp.stattrackers.core.registry.ConfigDrivenRegistry
import com.willfp.stattrackers.stats.service.Stat
import com.willfp.stattrackers.stats.service.StatService
import com.willfp.stattrackers.targets.service.StatTarget
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.core.platform.safeNamespacedKeyOf
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.holder.slot.SlotType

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
    tracker = tracker,
    counters = emptyList()
)

fun statServiceOf(vararg stats: Stat): StatService = StatService(
    mockk<ConfigDrivenRegistry<Stat>> {
        every { all() } returns stats.toList()
        every { find(any()) } answers { stats.firstOrNull { stat -> stat.id == firstArg<String?>() } }
    }
)
