package net.msrandom.witchery.mutations.data

import net.msrandom.witchery.mutations.WitcheryMutations
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.TagsProvider
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffects
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class MutationMobEffectTagsProvider(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : TagsProvider<MobEffect>(packOutput, Registries.MOB_EFFECT, lookupProvider, WitcheryMutations.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(PARASYTIC_LOUSE_APPLY_AFTER_DAMAGE).add(MobEffects.REGENERATION.key!!, MobEffects.POISON.key!!)
    }
}
