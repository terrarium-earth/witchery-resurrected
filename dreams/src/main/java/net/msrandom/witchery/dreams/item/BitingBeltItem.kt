package net.msrandom.witchery.dreams.item

import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.msrandom.witchery.item.ItemWitchesClothes
import net.msrandom.witchery.mutations.item.LouseContents
import net.msrandom.witchery.mutations.item.MutationComponents.louseContents
import net.msrandom.witchery.util.asTranslated

class BitingBeltItem(properties: Properties) : ItemWitchesClothes(Type.LEGGINGS, properties) {
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)

        val louseContents = stack.get(louseContents) ?: return

        louseContents.addPotionTooltip(
            "$descriptionId.wearer".asTranslated,
            context,
            tooltipComponents,
            tooltipFlag,
        )
    }
}
