package wiki.ecohub.stattrackers

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataAdapterContext
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.game.item.FastItemStack
import wiki.ecohub.game.item.fast
import java.util.concurrent.ConcurrentHashMap

/** A persistent data container that keeps values in memory, with nested containers of the same kind. */
fun fakeContainer(): PersistentDataContainer {
    val values = ConcurrentHashMap<NamespacedKey, Any>()
    val context = mockk<PersistentDataAdapterContext> {
        every { newPersistentDataContainer() } answers { fakeContainer() }
    }

    return mockk {
        every { get(any(), any<PersistentDataType<Any, Any>>()) } answers { values[firstArg()] }
        every { set(any(), any<PersistentDataType<Any, Any>>(), any()) } answers {
            values[firstArg()] = thirdArg()
        }
        every { remove(any()) } answers { values.remove(firstArg<NamespacedKey>()) }
        every { has(any(), any<PersistentDataType<Any, Any>>()) } answers {
            values.containsKey(firstArg<NamespacedKey>())
        }
        every { adapterContext } returns context
    }
}

private val fastFacadeMockedOnce: Unit by lazy { mockkStatic("wiki.ecohub.game.item.ItemStacksKt") }

/** An item of [type] and [amount] whose `fast()` container keeps values in memory. */
fun fakeItem(type: Material = Material.DIAMOND_SWORD, amount: Int = 1): ItemStack {
    offlineKeys()
    fastFacadeMockedOnce

    val container = fakeContainer()
    val fastItem = mockk<FastItemStack> { every { persistentDataContainer } returns container }

    return mockk(relaxed = true) {
        every { fast() } returns fastItem
        every { this@mockk.type } returns type
        every { this@mockk.amount } returns amount
    }
}
