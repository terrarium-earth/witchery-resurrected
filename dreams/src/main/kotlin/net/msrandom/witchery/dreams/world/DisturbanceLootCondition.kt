package net.msrandom.witchery.dreams.world

import net.minecraft.advancements.critereon.MinMaxBounds
import net.minecraft.world.level.storage.loot.LootContext
import net.minecraft.world.level.storage.loot.parameters.LootContextParams
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType
import net.msrandom.witchery.dreams.NightmareType
import net.msrandom.witchery.dreams.nightmareEffectStrength

class DisturbanceLootCondition(val disturbanceBounds: MinMaxBounds.Doubles) : LootItemCondition {
    override fun getType() = TYPE

    override fun test(context: LootContext): Boolean {
        val pos = context.getParam(LootContextParams.ORIGIN)
        val disturbance = context.level.nightmareEffectStrength(pos, 1f, NightmareType::disturbanceRange)

        return disturbanceBounds.matches(disturbance)
    }

    companion object {
        val TYPE = LootItemConditionType(
            MinMaxBounds.Doubles.CODEC
                .fieldOf("bounds")
                .xmap(::DisturbanceLootCondition, DisturbanceLootCondition::disturbanceBounds)
        )
    }
}
