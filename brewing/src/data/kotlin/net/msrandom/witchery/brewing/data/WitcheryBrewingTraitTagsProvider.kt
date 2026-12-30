package net.msrandom.witchery.brewing.data

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.EntityTypeTagsProvider
import net.minecraft.data.tags.TagsProvider
import net.minecraft.tags.TagKey
import net.msrandom.witchery.brewing.entity.BrewingEntities
import net.msrandom.witchery.data.UNDEAD_TRAIT_TAG
import net.msrandom.witchery.tags.WitcheryTags
import net.msrandom.witchery.transformation.PlayerTrait
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

@JvmField
val IMMUNE_TO_DISEASE_TRAIT_TAG: TagKey<PlayerTrait> = TagKey.create(PlayerTrait.REGISTRY.key(), WitcheryBrewing.identifier("immune_to_disease"))

class WitcheryBrewingTraitTagsProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper?
) : TagsProvider<PlayerTrait>(output, PlayerTrait.REGISTRY.key(), lookupProvider, WitcheryBrewing.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(IMMUNE_TO_DISEASE_TRAIT_TAG).addTag(UNDEAD_TRAIT_TAG)
    }
}
