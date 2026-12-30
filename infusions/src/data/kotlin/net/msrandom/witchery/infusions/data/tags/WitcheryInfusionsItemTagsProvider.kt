package net.msrandom.witchery.infusions.data.tags

import net.msrandom.witchery.infusions.WitcheryInfusions
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.ItemTagsProvider
import net.minecraft.tags.ItemTags
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.infusions.item.InfusionItems
import net.msrandom.witchery.tags.WitcheryTags
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class WitcheryInfusionsItemTagsProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    blockTags: CompletableFuture<TagLookup<Block>>,
    existingFileHelper: ExistingFileHelper,
) : ItemTagsProvider(output, lookupProvider, blockTags, WitcheryInfusions.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(ItemTags.DYEABLE).add(InfusionItems.seepingShoes)

        tag(Tags.Items.ARMORS).add(
            InfusionItems.seepingShoes,
            InfusionItems.rubySlippers,
        )

        tag(WitcheryTags.RESPECTS_INVISIBILITY).add(InfusionItems.witchesHand)
    }
}
