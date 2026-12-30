package net.msrandom.witchery.brewing.actions.effects

import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.msrandom.witchery.brewing.actions.BrewBuilder
import net.msrandom.witchery.brewing.actions.BrewDataBuilder
import net.msrandom.witchery.brewing.block.entity.CapacityCounter
import net.msrandom.witchery.brewing.item.BrewingComponents
import net.msrandom.witchery.brewing.item.BrewingItems
import net.msrandom.witchery.brewing.item.ItemEndlessWaterBrew

abstract class CustomItemBrewEffect(color: Int) : BrewEffect(color) {
    override val type
        get() = BrewEffectType.EXCLUSIVE_EFFECT

    override fun checkRuined(brewBuilder: BrewBuilder, capacityCounter: CapacityCounter) =
        brewBuilder.data.effects.isNotEmpty() || super.checkRuined(brewBuilder, capacityCounter)
}

class EndlessWaterBrewEffect : CustomItemBrewEffect(0) {
    override fun bottle(
        data: BrewDataBuilder,
        effect: ItemBrewEffectInstance,
        capacityUsed: Int,
        forcedColor: DyeColor?,
    ): ItemStack {
        val stack = ItemStack(BrewingItems.endlessWaterBrew)
        val amount = when (effect.amplifier) {
            0 -> MISSING_95_PERCENT
            1 -> MISSING_80_PERCENT
            2 -> MISSING_50_PERCENT
            else -> 0
        }

        stack.set(BrewingComponents.endlessWaterAmount, amount)

        return stack
    }

    companion object {
        private const val MISSING_95_PERCENT = (95 * ItemEndlessWaterBrew.CAPACITY) / 100
        private const val MISSING_80_PERCENT = (80 * ItemEndlessWaterBrew.CAPACITY) / 100
        private const val MISSING_50_PERCENT = (50 * ItemEndlessWaterBrew.CAPACITY) / 100
    }
}

class CombustionBrewEffect : CustomItemBrewEffect(0) {
    override fun bottle(
        data: BrewDataBuilder,
        effect: ItemBrewEffectInstance,
        capacityUsed: Int,
        forcedColor: DyeColor?,
    ): ItemStack {
        val stack = ItemStack(BrewingItems.combustionBrew)
        val strength = effect.amplifier
        if (strength > 0) {
            stack.set(BrewingComponents.combustionBrewLevel, strength)
        }
        return stack
    }
}
