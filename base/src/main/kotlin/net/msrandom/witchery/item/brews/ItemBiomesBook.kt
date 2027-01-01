package net.msrandom.witchery.item.brews

import net.minecraft.network.chat.Component
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.item.WitcheryItemBook
import net.msrandom.witchery.util.asComponent
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeDescriptionId
import net.msrandom.witchery.util.translationComponent

class ItemBiomesBook(properties: Item.Properties) : WitcheryItemBook(properties) {
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        val biomeId = stack.get(WitcheryComponents.biome)?.key?.location()

        if (biomeId != null) {
            tooltipComponents.add(
                translationComponent(
                    "$descriptionId.current_page",
                    makeDescriptionId("biome", biomeId).asTranslated
                )
            )

            tooltipComponents.add("".asComponent)
        }

        tooltipComponents.add("$descriptionId.tip".asTranslated)
    }

    override fun hasCraftingRemainingItem(stack: ItemStack) = true
    override fun getCraftingRemainingItem(stack: ItemStack): ItemStack = defaultInstance
}
