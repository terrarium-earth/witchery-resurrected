package net.msrandom.witchery.dreams.data

import net.minecraft.advancements.critereon.MinMaxBounds
import net.minecraft.core.HolderLookup
import net.minecraft.data.loot.BlockLootSubProvider
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.msrandom.witchery.dreams.block.DreamBlocks
import net.msrandom.witchery.dreams.item.DreamItems
import net.msrandom.witchery.dreams.world.DisturbanceLootCondition

class DreamsBlockLootSubProvider(
    registries: HolderLookup.Provider
) : BlockLootSubProvider(emptySet(), FeatureFlags.DEFAULT_FLAGS, registries) {
    override fun generate() {
        add(
            DreamBlocks.wispyCotton,
            applyExplosionDecay(
                DreamBlocks.wispyCotton,
                LootTable.lootTable()
                    .withPool(
                        LootPool.lootPool()
                            .add(
                                LootItem.lootTableItem(DreamItems.disturbedCotton)
                                    .`when` {
                                        DisturbanceLootCondition(
                                            MinMaxBounds.Doubles.atLeast(0.1),
                                        )
                                    }
                                    .otherwise(LootItem.lootTableItem(DreamBlocks.wispyCotton))
                            ),
                    ),
            )
        )
    }

    override fun getKnownBlocks() = setOf(DreamBlocks.wispyCotton)
}
