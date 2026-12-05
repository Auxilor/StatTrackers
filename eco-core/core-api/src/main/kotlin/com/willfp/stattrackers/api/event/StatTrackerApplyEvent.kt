package com.willfp.stattrackers.api.event

import com.willfp.stattrackers.api.stat.Stat
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import org.bukkit.inventory.ItemStack

/**
 * Fired before [player] puts the tracker of [stat] on [item], when closing the tracker menu or through
 * the API. Cancelling it leaves the stat off the item, and the menu gives the tracker back.
 */
class StatTrackerApplyEvent(
    player: Player,
    val item: ItemStack,
    override val stat: Stat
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
