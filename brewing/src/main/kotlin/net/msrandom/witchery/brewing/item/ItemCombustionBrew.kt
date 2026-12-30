package net.msrandom.witchery.brewing.item

import net.minecraft.network.chat.Component
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.RecipeType
import net.msrandom.witchery.util.asTranslated

class ItemCombustionBrew(properties: Properties) : Item(properties) {
    override fun isFoil(stack: ItemStack) = true

    override fun appendHoverText(
        stack: ItemStack,
        context: TooltipContext,
        tooltipComponents: MutableList<Component>,
        tooltipFlag: TooltipFlag,
    ) {
        val level = getLevel(stack)

        // TODO One translation component
        tooltipComponents.add("$descriptionId.tip".asTranslated.append(" ").append("potion.potency.$level".asTranslated))
    }

    override fun getBurnTime(stack: ItemStack, recipeType: RecipeType<*>?) = BURN_TIMES[getLevel(stack)]

    companion object {
        val COLORS = intArrayOf(0xFFA65E, 0xFF8E38, 0xFF710C, 0xE05900)
        private val BURN_TIMES = intArrayOf(2400, 5000, 10000, 50000)

        fun getLevel(stack: ItemStack): Int = stack.getOrDefault(BrewingComponents.combustionBrewLevel, 0)
    }
}
