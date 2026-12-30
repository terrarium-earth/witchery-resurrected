package net.msrandom.witchery.werewolves.data

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.EntityTypeTagsProvider
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.EntityType
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.brewing.data.IMMUNE_TO_DISEASE_ENTITY_TAG
import net.msrandom.witchery.werewolves.entity.WerewolvesEntities
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

@JvmField
val TRANSFORMED_LYCANTHROPE_ENTITY_TAG: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, WitcheryWerewolves.identifier("transformed_lycanthrope"))

class WerewolvesEntityTagsProvider(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : EntityTypeTagsProvider(packOutput, lookupProvider, WitcheryWerewolves.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(TRANSFORMED_LYCANTHROPE_ENTITY_TAG).add(WerewolvesEntities.werewolf)
        tag(IMMUNE_TO_DISEASE_ENTITY_TAG).addTag(TRANSFORMED_LYCANTHROPE_ENTITY_TAG)
    }
}
