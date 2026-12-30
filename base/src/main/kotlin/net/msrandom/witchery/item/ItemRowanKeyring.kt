package net.msrandom.witchery.item

import com.mojang.serialization.Codec
import net.minecraft.core.GlobalPos
import net.minecraft.network.chat.Component
import net.minecraft.world.entity.SlotAccess
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.ClickAction
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.item.ItemBoundWaystone.Companion.locationComponent
import net.msrandom.witchery.item.ItemRowanDoorKey.Companion.overrideStacking

class ItemRowanKeyring(properties: Properties) : Item(properties) {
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

        stack.get(WitcheryComponents.keyRingKeys)?.keyBindings?.forEach {
            tooltipComponents.add(it.locationComponent(WitcheryIngredientItems.DOOR_KEY))
        }
    }

    companion object {
        fun collectKeys(stack: ItemStack) =
            sequenceOf(stack.get(WitcheryComponents.locationBinding)).filterNotNull() +
                    (stack.get(WitcheryComponents.keyRingKeys)?.keyBindings ?: emptyList())
    }
}

data class KeyringKeys(val keyBindings: List<GlobalPos>) {
    companion object {
        val CODEC: Codec<KeyringKeys> = GlobalPos.CODEC.listOf().xmap(::KeyringKeys, KeyringKeys::keyBindings)
    }
}
