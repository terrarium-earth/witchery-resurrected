package net.msrandom.witchery.brewing.item

import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.msrandom.witchery.item.WitcheryItemBook
import net.msrandom.witchery.util.asTranslated

class ItemWitchesBrewsBook(properties: Properties) : WitcheryItemBook(properties) {
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        tooltipComponents.add("$descriptionId.tip".asTranslated)
    }
}
