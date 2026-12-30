package net.msrandom.witchery.item

import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.SwordItem
import net.minecraft.world.item.Tier
import net.neoforged.neoforge.common.ItemAbilities
import net.neoforged.neoforge.common.ItemAbility

class ArthanaItem(tier: Tier, properties: Properties) :
    SwordItem(tier, properties) {

    override fun canPerformAction(stack: ItemStack, itemAbility: ItemAbility) =
        itemAbility == ItemAbilities.SWORD_DIG
}
