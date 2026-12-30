package net.msrandom.witchery.villages.data

import net.minecraft.core.HolderLookup
import net.minecraft.data.loot.BlockLootSubProvider
import net.minecraft.resources.ResourceKey
import net.minecraft.world.flag.FeatureFlagSet
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.item.Item
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.storage.loot.LootTable
import net.msrandom.witchery.villages.block.VillageBlocks

class VillagesBlockLootSubProvider(registries: HolderLookup.Provider) : BlockLootSubProvider(emptySet(), FeatureFlags.DEFAULT_FLAGS, hashMapOf(), registries) {
    override fun generate() {
        for (stockade in VillageBlocks.stockades.values) {
            dropSelf(stockade)
        }
    }

    override fun getKnownBlocks() = VillageBlocks.stockades.values
}
