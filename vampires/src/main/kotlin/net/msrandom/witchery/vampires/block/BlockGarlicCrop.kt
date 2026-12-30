package net.msrandom.witchery.vampires.block

import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.msrandom.witchery.block.BlockWitchCrop
import net.msrandom.witchery.util.HOLD_SHIFT_TRANSLATION_KEY
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.toolTipKey

class BlockGarlicCrop(properties: Properties) : BlockWitchCrop(properties, true) {
    override fun getAgeProperty(): IntegerProperty = BlockStateProperties.AGE_5

    override fun appendHoverText(
        stack: ItemStack,
        context: Item.TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag)

        if (tooltipFlag.hasShiftDown()) {
            // TODO Add to JEI as well
            tooltipComponents.add(asItem().toolTipKey.asTranslated)
        } else {
            tooltipComponents.add(HOLD_SHIFT_TRANSLATION_KEY.asTranslated.withStyle(ChatFormatting.BLUE))
        }
    }
}
