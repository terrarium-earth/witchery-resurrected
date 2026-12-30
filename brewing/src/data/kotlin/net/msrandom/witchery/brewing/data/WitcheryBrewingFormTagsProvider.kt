package net.msrandom.witchery.brewing.data

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.EntityTypeTagsProvider
import net.minecraft.data.tags.TagsProvider
import net.minecraft.tags.TagKey
import net.msrandom.witchery.brewing.entity.BrewingEntities
import net.msrandom.witchery.tags.WitcheryTags
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.transformation.PlayerTrait
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

@JvmField
val IMMUNE_TO_DISEASE_FORM_TAG: TagKey<PlayerForm> = TagKey.create(PlayerForm.REGISTRY, WitcheryBrewing.identifier("immune_to_disease"))

class WitcheryBrewingFormTagsProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper?
) : TagsProvider<PlayerForm>(output, PlayerForm.REGISTRY, lookupProvider, WitcheryBrewing.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(IMMUNE_TO_DISEASE_FORM_TAG)
    }
}
