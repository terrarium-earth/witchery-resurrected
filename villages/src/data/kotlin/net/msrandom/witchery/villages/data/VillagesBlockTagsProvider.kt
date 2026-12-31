package net.msrandom.witchery.villages.data

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.tags.BlockTags
import net.msrandom.witchery.villages.WitcheryVillages
import net.msrandom.witchery.villages.block.VillageBlocks
import net.neoforged.neoforge.common.data.BlockTagsProvider
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class VillagesBlockTagsProvider(
    packOutput: PackOutput,
    provider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : BlockTagsProvider(packOutput, provider, WitcheryVillages.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(BlockTags.MINEABLE_WITH_AXE).add(*VillageBlocks.stockades.values.toTypedArray())
    }
}
