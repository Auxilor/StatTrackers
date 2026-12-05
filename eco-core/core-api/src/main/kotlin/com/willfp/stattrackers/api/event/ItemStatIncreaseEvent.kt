package com.willfp.stattrackers.api.event

import com.willfp.stattrackers.api.stat.Stat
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
    val item: ItemStack,
    override val stat: Stat,
    var amount: Double
) : PlayerEvent(player), Cancellable, StatEvent {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
