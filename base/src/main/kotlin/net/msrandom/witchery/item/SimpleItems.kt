package net.msrandom.witchery.item

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Rarity
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.level.Level

class ItemChargedAttunedStone(properties: Properties) : Item(properties) {
    override fun isFoil(stack: ItemStack) = true
}

class ItemBloodedWaystone(properties: Properties) : Item(properties) {
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
        ItemTaglockKit.getBoundEntityName(stack, context.level())?.let {
            tooltipComponents.add(it.copy().withStyle(ChatFormatting.DARK_PURPLE))
        }
    }
}
