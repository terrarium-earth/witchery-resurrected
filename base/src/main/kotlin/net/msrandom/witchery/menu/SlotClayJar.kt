package net.msrandom.witchery.menu

import net.minecraft.world.Container
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.init.items.WitcheryFumeItems
import net.msrandom.witchery.init.items.WitcheryGeneralItems

class SlotClayJar(inventory: Container, index: Int, x: Int, y: Int) : Slot(inventory, index, x, y) {
    override fun mayPlace(stack: ItemStack) = stack.item === WitcheryGeneralItems.CLAY_JAR
}
