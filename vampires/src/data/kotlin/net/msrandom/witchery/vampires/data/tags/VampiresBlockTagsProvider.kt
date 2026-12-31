package net.msrandom.witchery.vampires.data.tags

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.tags.BlockTags
import net.msrandom.witchery.vampires.block.VampireBlocks
import net.neoforged.neoforge.common.data.BlockTagsProvider
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class VampiresBlockTagsProvider(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : BlockTagsProvider(packOutput, lookupProvider, WitcheryVampires.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(BlockTags.CROPS).add(VampireBlocks.garlic)
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(VampireBlocks.bloodCrucible, VampireBlocks.sunCollector)
        tag(BlockTags.MINEABLE_WITH_AXE).addAll(VampireBlocks.COFFINS.values.map { it.key!! })
    }
}
