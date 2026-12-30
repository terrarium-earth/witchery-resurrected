package net.msrandom.witchery.item

import net.minecraft.world.entity.SlotAccess
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ClickAction
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.msrandom.witchery.init.items.WitcheryIngredientItems

class BoneNeedleItem(properties: Properties) : Item(properties) {
    override fun overrideStackedOnOther(stack: ItemStack, slot: Slot, action: ClickAction, player: Player): Boolean {
        if (action == ClickAction.SECONDARY) {
            return false
        }

        val current = slot.item

        if (!current.`is`(Items.FLINT)) {
            return false
        }

        if (current.count == 1) {
            slot.set(ItemStack(WitcheryIngredientItems.WAYSTONE))
            stack.consume(1, player)
        } else {
            return false
        }

        return true
    }

    override fun overrideOtherStackedOnMe(
        stack: ItemStack,
        other: ItemStack,
        slot: Slot,
        action: ClickAction,
        player: Player,
        access: SlotAccess,
    ): Boolean {
        if (action == ClickAction.SECONDARY) {
            return false
        }

        if (!other.`is`(Items.FLINT)) {
            return false
        }

        if (stack.count == 1) {
            slot.set(ItemStack(WitcheryIngredientItems.WAYSTONE))
            other.consume(1, player)
            return true
        } else if (other.count == 1) {
            access.set(ItemStack(WitcheryIngredientItems.WAYSTONE))
            other.consume(1, player)
            stack.consume(1, player)
            return true
        }

        return false
    }
}
