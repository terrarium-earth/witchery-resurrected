package net.msrandom.witchery.data.tags

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.TagsProvider
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.data.DISALLOW_POPPETS_TRAIT_TAG
import net.msrandom.witchery.data.IGNORES_POISON_AND_REGEN_TRAIT_TAG
import net.msrandom.witchery.data.INVERTED_HEALING_AND_HARM_TRAIT_TAG
import net.msrandom.witchery.data.SENSITIVE_TO_SMITE_TRAIT_TAG
import net.msrandom.witchery.data.UNDEAD_TRAIT_TAG
import net.msrandom.witchery.tags.WitcheryCreatureTraits
import net.msrandom.witchery.transformation.PlayerTrait
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class WitcheryTraitTagsProvider(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : TagsProvider<PlayerTrait>(packOutput, PlayerTrait.REGISTRY.key(), lookupProvider, WitcheryResurrected.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(WitcheryCreatureTraits.NO_VAMPIRIC_POPPET)

        tag(UNDEAD_TRAIT_TAG)
        tag(IGNORES_POISON_AND_REGEN_TRAIT_TAG)
        tag(INVERTED_HEALING_AND_HARM_TRAIT_TAG)
        tag(SENSITIVE_TO_SMITE_TRAIT_TAG)

        tag(DISALLOW_POPPETS_TRAIT_TAG).addTag(WitcheryCreatureTraits.NO_VAMPIRIC_POPPET)
    }
}
