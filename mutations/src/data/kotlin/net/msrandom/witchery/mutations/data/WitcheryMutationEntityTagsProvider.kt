package net.msrandom.witchery.mutations.data

import net.msrandom.witchery.mutations.WitcheryMutations
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.EntityTypeTagsProvider
import net.minecraft.tags.EntityTypeTags
import net.minecraft.world.entity.EntityType
import net.msrandom.witchery.brewing.WitcheryBrewing
import net.msrandom.witchery.infusions.InfusionsTags
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.mutations.block.BlockCritterSnare
import net.msrandom.witchery.mutations.entity.MutationEntities
import net.msrandom.witchery.tags.FamiliarTags
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class WitcheryMutationEntityTagsProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : EntityTypeTagsProvider(output, lookupProvider, WitcheryMutations.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS).add(MutationEntities.parasyticLouse)

        tag(EntityTypeTags.CAN_BREATHE_UNDER_WATER).add(MutationEntities.newt)

        tag(FamiliarTags.CAN_BE_FAMILIAR).add(MutationEntities.newt, MutationEntities.owl)

        tag(BlockCritterSnare.CAN_BE_TRIVIALLY_ENSNARED_TAG).add(
            WitcheryEntities.mandrake,
            MutationEntities.newt,
            MutationEntities.owl,
            EntityType.BAT,
            EntityType.SILVERFISH,
            EntityType.ENDERMITE,
            EntityType.ALLAY,
            EntityType.BEE,
            EntityType.CHICKEN,
            EntityType.AXOLOTL,
            EntityType.FROG,
            EntityType.PARROT,
            EntityType.RABBIT,
        )

        tag(FamiliarTags.FAMILIAR_GRANTS_BROOM_MASTERY).add(MutationEntities.owl)
        tag(InfusionsTags.FAMILIAR_INCREASES_INFUSION_CAPACITY).add(MutationEntities.owl)

        tag(FamiliarTags.FAMILIAR_GRANTS_KETTLE_BREW_MASTERY).add(MutationEntities.newt)
        tag(WitcheryBrewing.FAMILIAR_GRANTS_AMPLIFIED_FROGS_LEG).add(MutationEntities.newt)
        tag(WitcheryBrewing.FAMILIAR_GRANTS_CAULDRON_BREW_MASTERY).add(MutationEntities.newt)
    }
}
