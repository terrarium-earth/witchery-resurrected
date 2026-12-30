package net.msrandom.witchery.vampires.data.loot

import net.minecraft.advancements.critereon.StatePropertiesPredicate
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.BlockLootSubProvider
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.item.enchantment.Enchantments
import net.minecraft.world.level.block.BedBlock
import net.minecraft.world.level.block.state.properties.BedPart
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.functions.ApplyBonusCount
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition
import net.msrandom.witchery.vampires.block.VampireBlocks

class VampireBlockLootSubProvider(
    registries: HolderLookup.Provider,
) : BlockLootSubProvider(emptySet(), FeatureFlags.DEFAULT_FLAGS, registries) {
    override fun generate() {
        val enchantments = registries.lookupOrThrow(Registries.ENCHANTMENT)

        dropSelf(VampireBlocks.sunCollector)
        dropSelf(VampireBlocks.bloodCrucible)

        val garlicMaxAge = LootItemBlockStatePropertyCondition.hasBlockStateProperties(VampireBlocks.garlic)
            .setProperties(
                StatePropertiesPredicate.Builder.properties()
                    .hasProperty(BlockStateProperties.AGE_5, BlockStateProperties.MAX_AGE_5)
            )

        add(
            VampireBlocks.garlic,
            applyExplosionDecay(
                VampireBlocks.garlic,
                LootTable.lootTable()
                    .withPool(LootPool.lootPool().add(LootItem.lootTableItem(VampireBlocks.garlic)))
                    .withPool(
                        LootPool.lootPool()
                            .`when`(garlicMaxAge)
                            .add(
                                LootItem.lootTableItem(VampireBlocks.garlic)
                                    .apply(
                                        ApplyBonusCount.addBonusBinomialDistributionCount(
                                            enchantments.getOrThrow(Enchantments.FORTUNE),
                                            0.5714286F,
                                            3,
                                        )
                                    )
                            )
                    )
            )
        )

        dropSelf(VampireBlocks.garlicGarland)
        dropSelf(VampireBlocks.bloodedWool)

        for (holder in VampireBlocks.COFFINS.values) {
            add(
                holder.value(),
                createSinglePropConditionTable(
                    holder.value(),
                    BedBlock.PART,
                    BedPart.HEAD,
                ),
            )
        }
    }

    override fun getKnownBlocks() = VampireBlocks.entries
}
