package net.msrandom.witchery.werewolves.data

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.TagsProvider
import net.msrandom.witchery.brewing.data.IMMUNE_TO_DISEASE_FORM_TAG
import net.msrandom.witchery.data.DISALLOW_POPPETS_FORM_TAG
import net.msrandom.witchery.tags.WitcheryCreatureTraits
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerForms
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class WerewolvesPlayerFormTagsProvider(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : TagsProvider<PlayerForm>(packOutput, PlayerForm.REGISTRY, lookupProvider, WitcheryWerewolves.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG).add(WerewolvesPlayerForms.WOLF, WerewolvesPlayerForms.WOLFMAN)
        tag(IMMUNE_TO_DISEASE_FORM_TAG).addTag(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG)
        tag(WitcheryCreatureTraits.IGNORE_MAGICAL_PROTECTION).addTag(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG)
        tag(DISALLOW_POPPETS_FORM_TAG).addTag(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG)
    }
}
