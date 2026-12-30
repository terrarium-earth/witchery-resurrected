package net.msrandom.witchery.brewing.item

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.level.Level
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.item.ItemTaglockKit
import net.msrandom.witchery.item.Taglockable
import net.msrandom.witchery.util.asTranslated

class ItemPlayerCompass(properties: Properties) : Item(properties), Taglockable {
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)
        val name = ItemTaglockKit.getBoundEntityName(stack, context.level())
        if (name == null) {
            tooltipComponents.add("item.${WitcheryBrewing.MOD_ID}.taglock_kit.unbound".asTranslated)
        } else {
            tooltipComponents.add(name.copy().withStyle(ChatFormatting.DARK_PURPLE))
        }
    }
}
