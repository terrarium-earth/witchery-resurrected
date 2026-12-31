package net.msrandom.witchery.item

import net.minecraft.core.GlobalPos
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.msrandom.witchery.init.WitcheryComponents
import net.msrandom.witchery.util.asTranslated
import net.msrandom.witchery.util.makeDescriptionId
import net.msrandom.witchery.util.toolTipKey
import net.msrandom.witchery.util.translationComponent

class ItemBoundWaystone(properties: Properties) : Item(properties) {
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
        fun GlobalPos.locationComponent(item: Item) = translationComponent(
            item.toolTipKey,
            makeDescriptionId("dimension", dimension().location()).asTranslated,
            pos().x,
            pos().y,
            pos().z,
        )
    }
}
