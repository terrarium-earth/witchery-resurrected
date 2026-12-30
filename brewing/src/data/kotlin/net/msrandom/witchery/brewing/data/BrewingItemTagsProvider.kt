package net.msrandom.witchery.brewing.data

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.ItemTagsProvider
import net.minecraft.tags.BlockTags
import net.minecraft.tags.ItemTags
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.msrandom.witchery.brewing.item.BrewingItems
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class BrewingItemTagsProvider(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    blockTags: CompletableFuture<TagLookup<Block>>,
    existingFileHelper: ExistingFileHelper,
) : ItemTagsProvider(packOutput, lookupProvider, blockTags, WitcheryBrewing.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(ItemTags.DYEABLE).add(BrewingItems.brewBag)

        tag(ItemTags.FENCES).add(BrewingBlocks.perpetualIceFence.asItem())
        tag(ItemTags.FENCE_GATES).add(BrewingBlocks.perpetualIceFenceGate.asItem())
        tag(ItemTags.SLABS).add(BrewingBlocks.perpetualIceSlab.asItem())
        tag(ItemTags.DOORS).add(BrewingBlocks.perpetualIceDoor.asItem())
        tag(ItemTags.STAIRS).add(BrewingBlocks.perpetualIceStairs.asItem())

        tag(ItemTags.BOOKSHELF_BOOKS).add(BrewingItems.witchesBrewsBook)
    }
}
