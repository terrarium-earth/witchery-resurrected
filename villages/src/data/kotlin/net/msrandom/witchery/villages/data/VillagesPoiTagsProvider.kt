package net.msrandom.witchery.villages.data

import net.msrandom.witchery.villages.WitcheryVillages
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.PoiTypeTagsProvider
import net.minecraft.tags.PoiTypeTags
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class VillagesPoiTagsProvider(
    output: PackOutput,
    registries: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : PoiTypeTagsProvider(output, registries, WitcheryVillages.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(PoiTypeTags.ACQUIRABLE_JOB_SITE).add(WitcheryVillages.apothecaryPoi.key!!)
    }
}
