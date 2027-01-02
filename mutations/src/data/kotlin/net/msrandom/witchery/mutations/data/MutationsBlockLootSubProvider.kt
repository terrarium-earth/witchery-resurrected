package net.msrandom.witchery.mutations.data

import net.minecraft.core.HolderLookup
import net.minecraft.data.loot.BlockLootSubProvider
import net.minecraft.world.flag.FeatureFlags
import net.msrandom.witchery.mutations.block.MutationBlocks

class MutationsBlockLootSubProvider(
    registries: HolderLookup.Provider
) : BlockLootSubProvider(emptySet(), FeatureFlags.DEFAULT_FLAGS, hashMapOf(), registries) {
    override fun generate() {
        dropSelf(MutationBlocks.critterSnare)
        dropSelf(MutationBlocks.bloodPoppy)
    }

    override fun getKnownBlocks() = setOf(MutationBlocks.critterSnare, MutationBlocks.bloodPoppy)
}
