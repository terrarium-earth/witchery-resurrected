package net.msrandom.witchery.infusions.data.tags

import net.msrandom.witchery.infusions.WitcheryInfusions
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.DamageTypeTagsProvider
import net.minecraft.tags.DamageTypeTags
import net.msrandom.witchery.infusions.rite.RiteEffectInfusePlayers
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class WitcheryInfusionsDamageTypeTagProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : DamageTypeTagsProvider(output, lookupProvider, WitcheryInfusions.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(RiteEffectInfusePlayers.BYPASS_TOTEM_OF_UNDYING).add(RiteEffectInfusePlayers.INFUSION_DAMAGE_TYPE)
        tag(DamageTypeTags.PANIC_CAUSES).add(RiteEffectInfusePlayers.INFUSION_DAMAGE_TYPE)
        tag(DamageTypeTags.BYPASSES_ARMOR).add(RiteEffectInfusePlayers.INFUSION_DAMAGE_TYPE)
        tag(DamageTypeTags.BYPASSES_WOLF_ARMOR).add(RiteEffectInfusePlayers.INFUSION_DAMAGE_TYPE)
        tag(DamageTypeTags.AVOIDS_GUARDIAN_THORNS).add(RiteEffectInfusePlayers.INFUSION_DAMAGE_TYPE)
        tag(DamageTypeTags.ALWAYS_TRIGGERS_SILVERFISH).add(RiteEffectInfusePlayers.INFUSION_DAMAGE_TYPE)
        tag(DamageTypeTags.NO_KNOCKBACK).add(RiteEffectInfusePlayers.INFUSION_DAMAGE_TYPE)
        tag(Tags.DamageTypes.IS_POISON).add(RiteEffectInfusePlayers.INFUSION_DAMAGE_TYPE)
        tag(Tags.DamageTypes.IS_MAGIC).add(RiteEffectInfusePlayers.INFUSION_DAMAGE_TYPE)
    }
}
