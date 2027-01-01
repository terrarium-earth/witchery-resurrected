package net.msrandom.witchery.brewing.inventory

import net.minecraft.core.component.DataComponents
import net.minecraft.world.Container
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.ItemContainerContents
import net.msrandom.witchery.brewing.inventory.SlotBrew.Companion.isBrew
import net.msrandom.witchery.brewing.inventory.SlotBrew.Companion.wrapContents
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.util.iterator

class ContainerBrewBag(windowId: Int, inventory: Inventory) : AbstractContainerMenu(BrewingContainers.brewBag, windowId) {
    private val stack: ItemStack
    private val container: Container

    init {
        val player = inventory.player

        this.stack = player.getItemInHand(player.usedItemHand)
        this.container = wrapContents(stack, 8)

        for (slot in 0..<8) {
            this.addSlot(SlotBrew(container, slot, slot * 18 + 17, 20, false))
        }

        for (y in 0..<3) {
            for (x in 0..<9) {
                this.addSlot(BrewBagSlot(player.getInventory(), x + y * 9 + 9, x * 18 + 8, y * 18 + 51))
            }
        }

        for (slot in 0..<Inventory.getSelectionSize()) {
            this.addSlot(BrewBagSlot(player.getInventory(), slot, slot * 18 + 8, 109))
        }
    }

    override fun removed(player: Player) {
        super.removed(player)

        if (!player.level().isClientSide) {
            val itemContainer = ItemContainerContents.fromItems(container.iterator().toList())
            stack.set(DataComponents.CONTAINER, itemContainer)
        }
    }

    override fun stillValid(player: Player): Boolean {
        return player.isUsingItem && player.getUseItem().item == BrewingItems.brewBag
    }

    override fun quickMoveStack(player: Player, index: Int): ItemStack {
        var returnStack = ItemStack.EMPTY
        val slot = this.slots[index]

        if (!slot.hasItem()) {
            return returnStack
        }

        val stack = slot.item

        if (!isBrew(stack, false)) {
            return returnStack
        }

        returnStack = stack.copy()

        if (index < 9) {
            if (!this.moveItemStackTo(stack, 9, this.slots.size, true)) {
                return ItemStack.EMPTY
            }
        } else if (!this.moveItemStackTo(stack, 0, 9, false)) {
            return ItemStack.EMPTY
        }

        slot.setChanged()
        return returnStack
    }
}

private class BrewBagSlot : Slot {
    constructor(container: Container, index: Int, x: Int, y: Int) : super(container, index, x, y)

    override fun mayPickup(player: Player): Boolean {
        return super.mayPickup(player) && !this.item.`is`(BrewingItems.brewBag)
    }
}
