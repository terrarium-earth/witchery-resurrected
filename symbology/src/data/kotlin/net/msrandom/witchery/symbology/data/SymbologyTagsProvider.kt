package net.msrandom.witchery.symbology.data

import net.msrandom.witchery.symbology.WitcherySymbology
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.ItemTagsProvider
import net.minecraft.tags.BlockTags
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.symbology.item.SymbologyItems
import net.msrandom.witchery.tags.WitcheryTags
import net.neoforged.neoforge.common.data.BlockTagsProvider
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class SymbologyBlockTagsProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : BlockTagsProvider(output, lookupProvider, WitcherySymbology.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(HARDENS_TO_STONE)
            .add(Blocks.COBBLESTONE)
            .addTags(BlockTags.DIRT, BlockTags.PLANKS)
    }
}

class SymbologyItemTagsProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    blockTags: CompletableFuture<TagLookup<Block>>,
    existingFileHelper: ExistingFileHelper?
) : ItemTagsProvider(output, lookupProvider, blockTags, WitcherySymbology.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(WitcheryTags.RESPECTS_INVISIBILITY).add(SymbologyItems.mysticBranch)
    }
}
