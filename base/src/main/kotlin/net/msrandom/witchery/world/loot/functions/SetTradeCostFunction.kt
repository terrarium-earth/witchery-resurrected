package net.msrandom.witchery.world.loot.functions

import com.mojang.serialization.MapCodec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.util.Mth
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.enchantment.LevelBasedValue
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition
import net.msrandom.witchery.entity.trade.VillagerTrade
import net.msrandom.witchery.init.WitcheryComponents

class SetTradeCostFunction(
    predicates: List<LootItemCondition>,
    val minimumCount: LevelBasedValue,
    val maximumCount: LevelBasedValue,
) : LootItemConditionalFunction(predicates) {
    override fun getReferencedContextParams() = setOf(VillagerTrade.ADDITIONAL_COST_COMPONENT_ALLOWED)

    override fun getType() = TYPE

    override fun run(
        stack: ItemStack,
        context: LootContext
    ): ItemStack {
        stack.set(
            WitcheryComponents.additionalTradeCost,
            Mth.nextInt(
                context.random,
                minimumCount.calculate(stack.count).toInt(),
                maximumCount.calculate(stack.count).toInt(),
            )
        )

        return stack
    }

    companion object {
        val MAP_CODEC: MapCodec<SetTradeCostFunction> = RecordCodecBuilder.mapCodec {
            commonFields(it).and(
                it.group(
                    LevelBasedValue.CODEC.fieldOf("min").forGetter(SetTradeCostFunction::minimumCount),
                    LevelBasedValue.CODEC.fieldOf("max").forGetter(SetTradeCostFunction::maximumCount),
                )
            ).apply(it, ::SetTradeCostFunction)
        }

        val TYPE = LootItemFunctionType(MAP_CODEC)
    }
}
