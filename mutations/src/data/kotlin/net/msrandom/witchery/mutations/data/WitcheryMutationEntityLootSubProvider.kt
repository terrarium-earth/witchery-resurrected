package net.msrandom.witchery.mutations.data

import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.EntityLootSubProvider
import net.minecraft.world.entity.EntityType
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.item.Items
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.item.enchantment.LevelBasedValue
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator
import net.msrandom.witchery.common.LevelBasedNumberProvider
import net.msrandom.witchery.mutations.block.MutationBlocks
import net.msrandom.witchery.mutations.entity.MutationEntities
import net.msrandom.witchery.world.loot.functions.SpecificEnchantmentLevelProvider
import java.util.stream.Stream
import java.util.stream.StreamSupport

class WitcheryMutationEntityLootSubProvider(
    registries: HolderLookup.Provider,
) : EntityLootSubProvider(FeatureFlags.DEFAULT_FLAGS, registries) {
    override fun generate() {
        val enchantments = registries.lookupOrThrow(Registries.ENCHANTMENT)
        val looting = enchantments.getOrThrow(Enchantments.LOOTING)

        add(
            MutationEntities.wingedMonkey,
            LootTable
                .lootTable()
                .withPool(
                    LootPool
                        .lootPool()
                        .add(LootItem.lootTableItem(Items.FEATHER))
                        .apply(SetItemCountFunction.setCount(UniformGenerator.between(0f, 2f)))
                        .apply(
                            SetItemCountFunction.setCount(
                                UniformGenerator(
                                    ConstantValue.exactly(0f),
                                    LevelBasedNumberProvider(
                                        SpecificEnchantmentLevelProvider(looting),
                                        ConstantValue.exactly(0f),
                                        LevelBasedValue.perLevel(1f),
                                    )
                                ), true
                            )
                        )
                ),
        )

        add(MutationEntities.parasyticLouse, LootTable.lootTable())
    }

    override fun getKnownEntityTypes(): Stream<EntityType<*>> =
        StreamSupport.stream(MutationEntities.entries.spliterator(), false)
            .filter { it !in listOf(MutationEntities.owl, MutationEntities.newt) }
}
