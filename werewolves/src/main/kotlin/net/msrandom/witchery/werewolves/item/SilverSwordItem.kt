package net.msrandom.witchery.werewolves.item

import net.minecraft.network.chat.Component
import net.minecraft.world.item.*
import net.minecraft.world.item.Tier
import net.msrandom.witchery.util.asTranslated

object SilverTier : Tier by Tiers.GOLD {
    override fun getEnchantmentValue() = Tiers.IRON.enchantmentValue

    override fun toString() = "SILVER"
}

class SilverSwordItem(properties: Properties) : SwordItem(SilverTier, properties) {
    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        tooltipComponents.add("$descriptionId.tip".asTranslated)
    }
}
