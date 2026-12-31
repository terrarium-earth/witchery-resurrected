package net.msrandom.witchery.brewing.data

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.tags.BlockTags
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.neoforged.neoforge.common.data.BlockTagsProvider
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class BrewingBlockTagsProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    modId: String,
    existingFileHelper: ExistingFileHelper?
) : BlockTagsProvider(output, lookupProvider, modId, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(BlockTags.FENCES).add(BrewingBlocks.perpetualIceFence)
        tag(BlockTags.FENCE_GATES).add(BrewingBlocks.perpetualIceFenceGate)
        tag(BlockTags.SLABS).add(BrewingBlocks.perpetualIceSlab)
        tag(BlockTags.DOORS).add(BrewingBlocks.perpetualIceDoor)
        tag(BlockTags.PRESSURE_PLATES).add(BrewingBlocks.perpetualIcePressurePlate)
        tag(BlockTags.STAIRS).add(BrewingBlocks.perpetualIceStairs)

        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(
            BrewingBlocks.perpetualIceDoor,
            BrewingBlocks.perpetualIceFence,
            BrewingBlocks.perpetualIceFenceGate,
            BrewingBlocks.perpetualIcePressurePlate,
            BrewingBlocks.perpetualIceSlab,
            BrewingBlocks.perpetualIceStairs
        )
    }
}
