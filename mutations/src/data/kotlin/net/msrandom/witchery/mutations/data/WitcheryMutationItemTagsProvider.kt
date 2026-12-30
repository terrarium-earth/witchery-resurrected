package net.msrandom.witchery.mutations.data

import net.msrandom.witchery.mutations.WitcheryMutations
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.ItemTagsProvider
import net.minecraft.tags.ItemTags
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.block.TrappedPlants
import net.msrandom.witchery.data.tags.KETTLE_BREW_TRAPPED_PLANT_EFFECT
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.mutations.entity.ai.NewtAi
import net.msrandom.witchery.mutations.item.MutationItems
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class WitcheryMutationItemTagsProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    blockTags: CompletableFuture<TagLookup<Block>>,
    existingFileHelper: ExistingFileHelper,
) : ItemTagsProvider(output, lookupProvider, blockTags, WitcheryMutations.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(NewtAi.NEWT_BREEDING_ITEM).add(WitcheryIngredientItems.toeOfFrog)
        tag(NewtAi.NEWT_HEALING_ITEM).add(Items.SPIDER_EYE)
        tag(ItemTags.DYEABLE).add(MutationItems.wingedMonkeyFez)

        tag(KETTLE_BREW_TRAPPED_PLANT_EFFECT).add(*MutationItems.entries.filter { it is TrappedPlants.TrappedPlant }.toTypedArray())

        tag(ItemTags.BOOKSHELF_BOOKS).add(MutationItems.mutationsBook)
    }
}
