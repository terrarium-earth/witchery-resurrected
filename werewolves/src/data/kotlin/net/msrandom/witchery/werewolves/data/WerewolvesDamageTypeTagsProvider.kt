package net.msrandom.witchery.werewolves.data

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.DamageTypeTagsProvider
import net.minecraft.tags.DamageTypeTags
import net.msrandom.witchery.werewolves.block.BlockBeartrap
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class WerewolvesDamageTypeTagsProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : DamageTypeTagsProvider(output, lookupProvider, WitcheryWerewolves.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        super.addTags(provider)

        tag(DamageTypeTags.BYPASSES_SHIELD).add(BlockBeartrap.DAMAGE_TYPE)
        tag(Tags.DamageTypes.IS_ENVIRONMENT).add(BlockBeartrap.DAMAGE_TYPE)
        tag(Tags.DamageTypes.IS_PHYSICAL).add(BlockBeartrap.DAMAGE_TYPE)
    }
}
