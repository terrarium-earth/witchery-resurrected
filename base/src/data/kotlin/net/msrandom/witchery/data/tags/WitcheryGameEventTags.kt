package net.msrandom.witchery.data.tags

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.GameEventTagsProvider
import net.minecraft.tags.GameEventTags
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.WitcheryGameEvents
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class WitcheryGameEventTags(output: PackOutput, provider: CompletableFuture<HolderLookup.Provider>, existingFileHelper: ExistingFileHelper) :
    GameEventTagsProvider(output, provider, WitcheryResurrected.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        super.addTags(provider)
        tag(GameEventTags.VIBRATIONS).add(WitcheryGameEvents.MANDRAKE_SCREAM.key!!)
    }
}
