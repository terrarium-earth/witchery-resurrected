package net.msrandom.witchery.item

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.msrandom.witchery.init.WitcheryComponents.biome
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeDescriptionId

class ItemBiomeNote(properties: Properties) : Item(properties) {
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component?>,
        tooltipFlag: TooltipFlag
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)

        val biome = stack.get(biome) ?: return

        tooltipComponents.add(
            makeDescriptionId(
                "biome",
                biome.key!!.location(),
            ).asTranslated.withStyle(ChatFormatting.DARK_PURPLE)
        )
    }
}
