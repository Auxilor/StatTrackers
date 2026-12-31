package wiki.ecohub.stattrackers.trackers.ui

import wiki.ecohub.stattrackers.trackers.service.TrackerService
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.ClickType
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryDragEvent

/** Stops players moving the item they hold while its tracker menu is open. */
class HeldItemGuard(
    private val trackers: TrackerService
) : Listener {
    @EventHandler(ignoreCancelled = true)
    fun preventHeldItemClick(event: InventoryClickEvent) {
        val session = trackers.session(event.whoClicked.uniqueId) ?: return
        val clicksHeldSlot = event.clickedInventory == event.view.bottomInventory && event.slot == session.slot
        val swapsHeldSlot = event.click == ClickType.NUMBER_KEY && event.hotbarButton == session.slot

        if (clicksHeldSlot || swapsHeldSlot) {
            event.isCancelled = true
        }
    }

    @EventHandler(ignoreCancelled = true)
    fun preventHeldItemDrag(event: InventoryDragEvent) {
        val session = trackers.session(event.whoClicked.uniqueId) ?: return
        val view = event.view
        val dragsOverHeldSlot = event.rawSlots.any {
            view.getInventory(it) == view.bottomInventory && view.convertSlot(it) == session.slot
        }

        if (dragsOverHeldSlot) {
            event.isCancelled = true
        }
    }
}
