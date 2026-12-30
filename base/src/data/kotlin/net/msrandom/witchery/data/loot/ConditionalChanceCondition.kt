package net.msrandom.witchery.data.loot

import net.minecraft.core.Holder
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.item.enchantment.LevelBasedValue
import net.minecraft.world.level.storage.loot.predicates.AnyOfCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition
import java.util.*

fun conditionalChanceCondition(
    condition: LootItemCondition.Builder,
    bonusEnchantment: Optional<Holder<Enchantment>>,
    modifiedChance: Float,
    normalChance: Float,
) = conditionalChanceCondition(
    condition,
    bonusEnchantment.map {
        LootItemCondition.Builder {
            LootItemRandomChanceWithEnchantedBonusCondition(
                modifiedChance,
                LevelBasedValue.constant(1f),
                it,
            )
        }
    }.orElse(LootItemRandomChanceCondition.randomChance(modifiedChance)),
    LootItemRandomChanceCondition.randomChance(normalChance)
)

fun conditionalChanceCondition(
    condition: LootItemCondition.Builder,
    modifiedCondition: LootItemCondition.Builder,
    normalCondition: LootItemCondition.Builder,
): AnyOfCondition.Builder = condition.and(modifiedCondition).or(
        condition.invert().and(normalCondition)
    )
