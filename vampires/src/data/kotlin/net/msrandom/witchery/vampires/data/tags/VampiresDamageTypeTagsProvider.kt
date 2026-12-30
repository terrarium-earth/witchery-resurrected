package net.msrandom.witchery.vampires.data.tags

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.DamageTypeTagsProvider
import net.minecraft.tags.DamageTypeTags
import net.msrandom.witchery.tags.WitcheryTags
import net.msrandom.witchery.vampires.damage.VampireDamageTypes
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class VampiresDamageTypeTagsProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : DamageTypeTagsProvider(output, lookupProvider, WitcheryVampires.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(DamageTypeTags.BYPASSES_ARMOR).add(VampireDamageTypes.SUN, VampireDamageTypes.VAMPIRE_FIRE, VampireDamageTypes.STAKE)
        tag(DamageTypeTags.IS_FIRE).add(VampireDamageTypes.VAMPIRE_FIRE)
        tag(DamageTypeTags.BURNS_ARMOR_STANDS).add(VampireDamageTypes.VAMPIRE_FIRE)
        tag(DamageTypeTags.NO_KNOCKBACK).add(VampireDamageTypes.SUN, VampireDamageTypes.VAMPIRE_FIRE, VampireDamageTypes.STAKE)
        tag(DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES).add(VampireDamageTypes.VAMPIRE_FIRE)
        tag(Tags.DamageTypes.IS_MAGIC).add(VampireDamageTypes.SUN, VampireDamageTypes.VAMPIRE_FIRE)
        tag(Tags.DamageTypes.IS_ENVIRONMENT).add(VampireDamageTypes.SUN, VampireDamageTypes.VAMPIRE_FIRE)
        tag(WitcheryTags.WOODEN_DAMAGE).add(VampireDamageTypes.STAKE)
    }
}
