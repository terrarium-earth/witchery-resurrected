package net.msrandom.witchery.mutations.data

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.msrandom.witchery.mutations.WitcheryMutations
import net.msrandom.witchery.mutations.block.MutationBlocks
import net.msrandom.witchery.tags.WitcheryTags
import net.neoforged.neoforge.common.data.BlockTagsProvider
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class MutationsBlockTagsProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : BlockTagsProvider(output, lookupProvider, WitcheryMutations.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(WitcheryTags.REQUIRES_BOLINE_FOR_DROPS).add(MutationBlocks.bloodPoppy)
    }
}
