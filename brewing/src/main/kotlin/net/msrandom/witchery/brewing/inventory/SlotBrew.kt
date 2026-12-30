package net.msrandom.witchery.brewing.inventory

import net.minecraft.core.component.DataComponents
import net.minecraft.world.Container
import net.minecraft.world.SimpleContainer
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.ItemContainerContents
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.util.TeleportationUtil

class SlotBrew(container: Container, slot: Int, x: Int, y: Int, private val cauldronOnly: Boolean) : Slot(container, slot, x, y) {
    override fun mayPlace(stack: ItemStack): Boolean {
        return isBrew(stack, cauldronOnly)
    }

    override fun getMaxStackSize() = if (cauldronOnly) {
        1
    } else {
        super.getMaxStackSize()
    }

    companion object {
        @JvmStatic
        fun isBrew(stack: ItemStack, onlyCustom: Boolean): Boolean {
            return (!onlyCustom && TeleportationUtil.isBrew(stack)) || stack.item === BrewingItems.splashBrew || stack.item === BrewingItems.lingeringBrew
        }

        @JvmStatic
        fun wrapContents(stack: ItemStack, size: Int): Container {
            val simpleContainer = SimpleContainer(size)

            val itemContainer = stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY)

            for (slot in 0..<itemContainer.slots) {
                simpleContainer.setItem(slot, itemContainer.getStackInSlot(slot))
            }

            return simpleContainer
        }
    }
}
