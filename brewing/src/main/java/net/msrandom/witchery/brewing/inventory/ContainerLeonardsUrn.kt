package net.msrandom.witchery.brewing.inventory

import net.minecraft.core.component.DataComponents
import net.minecraft.world.Container
import net.minecraft.world.entity.player.Inventory
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.ItemContainerContents
import net.msrandom.witchery.brewing.inventory.BrewingContainers.leonardsUrn
import net.msrandom.witchery.brewing.inventory.SlotBrew.Companion.isBrew
import net.msrandom.witchery.brewing.inventory.SlotBrew.Companion.wrapContents
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.brewing.item.ItemLeonardUrn
import net.msrandom.witchery.util.iterator

class ContainerLeonardsUrn(windowId: Int, inventory: Inventory) : AbstractContainerMenu(leonardsUrn, windowId) {
    private val stack: ItemStack
    private val container: Container

    val urnSize: Int
        get() = container.containerSize

    init {
        val player = inventory.player

        this.stack = player.getItemInHand(player.usedItemHand)

        val urnSize = (stack.item as ItemLeonardUrn).slots

        this.container = wrapContents(stack, urnSize)

        this.addSlot(SlotBrew(container, 0, 80, 22, true))

        if (urnSize >= 2) {
            this.addSlot(SlotBrew(container, 1, 80, 70, true))
        }

        if (urnSize >= 3) {
            this.addSlot(SlotBrew(container, 2, 103, 46, true))
        }

        if (urnSize >= 4) {
            this.addSlot(SlotBrew(container, 3, 56, 46, true))
        }

        for (y in 0..2) {
            for (x in 0..8) {
                this.addSlot(UrnBagSlot(player.getInventory(), x + y * 9 + 9, x * 18 + 8, y * 18 + 99))
            }
        }

        for (slot in 0..<Inventory.getSelectionSize()) {
            this.addSlot(UrnBagSlot(player.getInventory(), slot, slot * 18 + 8, 157))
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
        return player.getItemInHand(player.usedItemHand) == stack
    }

    override fun quickMoveStack(player: Player, index: Int): ItemStack {
        var returnStack = ItemStack.EMPTY
        val slot = this.slots.get(index)

        if (!slot.hasItem()) {
            return returnStack
        }

        val stack = slot.getItem()
        if (!isBrew(stack, true)) {
            return returnStack
        }

        returnStack = stack.copy()

        if (index < Inventory.getSelectionSize()) {
            if (!this.moveItemStackTo(stack, Inventory.getSelectionSize(), this.slots.size, true)) {
                return ItemStack.EMPTY
            }
        } else if (!this.moveItemStackTo(stack, 0, Inventory.getSelectionSize(), false)) {
            return ItemStack.EMPTY
        }

        slot.setChanged()

        return returnStack
    }
}

private class UrnBagSlot : Slot {
    constructor(container: Container, index: Int, x: Int, y: Int) : super(container, index, x, y)

    override fun mayPickup(player: Player): Boolean {
        return super.mayPickup(player) && this.item.item !in BrewingItems.leonardsUrns
    }
}