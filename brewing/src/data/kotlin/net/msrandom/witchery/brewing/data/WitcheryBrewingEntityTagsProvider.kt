package net.msrandom.witchery.brewing.data

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.EntityTypeTagsProvider
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.EntityType
import net.msrandom.witchery.brewing.entity.BrewingEntities
import net.msrandom.witchery.data.UNDEAD_ENTITY_TAG
import net.msrandom.witchery.tags.FamiliarTags
import net.msrandom.witchery.tags.WitcheryTags
import net.msrandom.witchery.transformation.PlayerTrait
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

@JvmField
val IMMUNE_TO_DISEASE_ENTITY_TAG: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, WitcheryBrewing.identifier("immune_to_disease"))

class WitcheryBrewingEntityTagsProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper?
) : EntityTypeTagsProvider(output, lookupProvider, WitcheryBrewing.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(WitcheryTags.DEMONIC_ENTITY).add(BrewingEntities.leonard)
        tag(WitcheryTags.DEMON_ENTITY).add(BrewingEntities.leonard)
        tag(IMMUNE_TO_DISEASE_ENTITY_TAG).addTags(UNDEAD_ENTITY_TAG, WitcheryTags.DEMONIC_ENTITY, Tags.EntityTypes.BOSSES)

        tag(Tags.EntityTypes.BOSSES).add(BrewingEntities.leonard)
        tag(WitcheryBrewing.FAMILIAR_GRANTS_TRIGGERED_DISPERSAL_ITEM_CURSE_MASTERY).add(EntityType.CAT)
    }
}
