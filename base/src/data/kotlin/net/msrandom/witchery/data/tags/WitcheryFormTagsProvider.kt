package net.msrandom.witchery.data.tags

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.TagsProvider
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.data.DISALLOW_POPPETS_FORM_TAG
import net.msrandom.witchery.transformation.PlayerForm
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class WitcheryFormTagsProvider(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : TagsProvider<PlayerForm>(packOutput, PlayerForm.REGISTRY, lookupProvider, WitcheryResurrected.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(DISALLOW_POPPETS_FORM_TAG)
    }
}
