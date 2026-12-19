package wiki.ecohub.stattrackers.api.event

import wiki.ecohub.stattrackers.api.stat.Stat
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import org.bukkit.inventory.ItemStack

/**
 * Fired before [amount] is added to [stat] on [item], which [player] has in one of the stat's target
 * slots, when the stat's counters count something or through the API. Cancelling it adds nothing.
 * Setting [amount] adds that instead.
 */
class ItemStatIncreaseEvent(
    player: Player,
    /** The item gaining the stat. */
    val item: ItemStack,
    override val stat: Stat,
    /** The amount to add. */
    var amount: Double
) : PlayerEvent(player), Cancellable, StatEvent {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun getHandlers(): HandlerList = handlerList

    /** Holds the handler list. */
    companion object {
        /** The handlers listening for this event. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
