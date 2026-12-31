package wiki.ecohub.stattrackers.targets.service

import wiki.ecohub.stattrackers.api.stat.StatTarget as ApiStatTarget
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.item.lookup.TestableItem
import wiki.ecohub.rules.holder.slot.SlotType

/** A group of items trackers can be applied to, from `targets.yml`. */
class StatTarget(
    override val id: String,
    val slotType: SlotType,
    val items: List<TestableItem>
) : ApiStatTarget {
    override val slot: String
        get() = slotType.id

    override fun matches(itemStack: ItemStack): Boolean = items.any { it.matches(itemStack) }

    override fun equals(other: Any?): Boolean = other is StatTarget && other.id == id

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "StatTarget(id='$id')"
}
