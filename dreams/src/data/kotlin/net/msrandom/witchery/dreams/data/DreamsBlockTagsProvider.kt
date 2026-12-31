package net.msrandom.witchery.dreams.data

import net.msrandom.witchery.dreams.WitcheryDreams
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.tags.BlockTags
import net.msrandom.witchery.dreams.block.DreamBlocks
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.BlockTagsProvider
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class DreamsBlockTagsProvider(
    packOutput: PackOutput,
    provider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : BlockTagsProvider(packOutput, provider, WitcheryDreams.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(WitcheryDreams.SPIRITS_SPAWNABLE_ON).addTags(BlockTags.ANIMALS_SPAWNABLE_ON, BlockTags.SAND)
        tag(BlockTags.MINEABLE_WITH_AXE).add(DreamBlocks.spinningWheel)

        tag(Tags.Blocks.RELOCATION_NOT_SUPPORTED).add(DreamBlocks.wormwoodCrop)
    }
}
