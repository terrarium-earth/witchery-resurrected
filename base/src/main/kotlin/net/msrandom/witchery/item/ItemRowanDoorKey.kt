package net.msrandom.witchery.item

import net.minecraft.network.chat.Component
import net.minecraft.world.entity.SlotAccess
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ClickAction
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.items.WitcheryGeneralItems
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.item.ItemBoundWaystone.Companion.locationComponent

class ItemRowanDoorKey(properties: Properties) : Item(properties) {
    override fun overrideOtherStackedOnMe(
        stack: ItemStack,
        other: ItemStack,
        slot: Slot,
        action: ClickAction,
        player: Player,
        access: SlotAccess,
    ) = overrideStacking(stack, other, slot)

    override fun overrideStackedOnOther(stack: ItemStack, slot: Slot, action: ClickAction, player: Player) =
        overrideStacking(stack, slot.item, slot)

    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)

        stack.get(WitcheryComponents.locationBinding)?.locationComponent(stack.item)?.let(tooltipComponents::add)
    }

    companion object {
        fun overrideStacking(stack: ItemStack, other: ItemStack, slot: Slot): Boolean {
            if (!other.`is`(WitcheryIngredientItems.DOOR_KEY) && !other.`is`(WitcheryIngredientItems.DOOR_KEYRING)) {
                return false
            }

            val keys = (ItemRowanKeyring.collectKeys(stack) + ItemRowanKeyring.collectKeys(other)).toList()

            if (keys.size <= 1) {
                return false
            }

            val count = (stack.count + other.count) / 2

            stack.count = 0
            other.count = 0

            val keyring = ItemStack(WitcheryIngredientItems.DOOR_KEYRING, count).apply {
                set(WitcheryComponents.keyRingKeys, KeyringKeys(keys))
            }

            slot.set(keyring)
            return true
        }
    }
}
