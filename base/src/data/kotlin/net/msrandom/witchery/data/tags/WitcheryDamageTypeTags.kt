package net.msrandom.witchery.data.tags

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.DamageTypeTagsProvider
import net.minecraft.tags.DamageTypeTags
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.tags.WitcheryTags
import net.msrandom.witchery.util.BoilDamage
import net.msrandom.witchery.util.WitcheryDamageTypes
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class WitcheryDamageTypeTags(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : DamageTypeTagsProvider(packOutput, lookupProvider, WitcheryResurrected.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(DamageTypeTags.BYPASSES_ARMOR).add(
            BoilDamage.DAMAGE_TYPE,
            WitcheryDamageTypes.SILVER,
            WitcheryDamageTypes.DEMONIC,
        )

        tag(DamageTypeTags.IS_FIRE).add(BoilDamage.DAMAGE_TYPE)

        tag(DamageTypeTags.BURNS_ARMOR_STANDS).add(BoilDamage.DAMAGE_TYPE)

        tag(DamageTypeTags.NO_KNOCKBACK).add(BoilDamage.DAMAGE_TYPE)

        tag(DamageTypeTags.AVOIDS_GUARDIAN_THORNS).add(WitcheryDamageTypes.SILVER, WitcheryDamageTypes.DEMONIC)
        tag(DamageTypeTags.WITCH_RESISTANT_TO).add(WitcheryDamageTypes.SILVER, WitcheryDamageTypes.DEMONIC)
        tag(WitcheryTags.SILVER_DAMAGE).add(WitcheryDamageTypes.SILVER)
        tag(WitcheryTags.DEMONIC_DAMAGE).add(WitcheryDamageTypes.DEMONIC)

        tag(DamageTypeTags.BYPASSES_EFFECTS).add(WitcheryDamageTypes.DEMONIC)
        tag(Tags.DamageTypes.IS_MAGIC).add(WitcheryDamageTypes.DEMONIC)
    }
}
