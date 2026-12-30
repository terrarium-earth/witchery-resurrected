package net.msrandom.witchery.vampires.data.tags

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.EntityTypeTagsProvider
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.EntityTypeTags
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.EntityType
import net.msrandom.witchery.data.UNDEAD_ENTITY_TAG
import net.msrandom.witchery.tags.WitcheryTags
import net.msrandom.witchery.vampires.entity.VampireEntities
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

@JvmField
val VAMPIRE_ENTITY_TAG: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, WitcheryVampires.identifier("vampire"))

class VampiresEntityTagsProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : EntityTypeTagsProvider(output, lookupProvider, WitcheryVampires.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(WitcheryTags.DEMONIC_ENTITY).add(VampireEntities.lilith)
        tag(WitcheryTags.DEMON_ENTITY).add(VampireEntities.lilith)

        tag(UNDEAD_ENTITY_TAG).addTag(VAMPIRE_ENTITY_TAG)
        tag(EntityTypeTags.IGNORES_POISON_AND_REGEN).add(VampireEntities.vampire)
        tag(EntityTypeTags.INVERTED_HEALING_AND_HARM).add(VampireEntities.vampire)
        tag(EntityTypeTags.SENSITIVE_TO_SMITE).add(VampireEntities.vampire)

        tag(VAMPIRE_ENTITY_TAG)
            .add(VampireEntities.vampire)
            .addOptional(ResourceLocation.fromNamespaceAndPath("vampirism", "vampire"))

        tag(Tags.EntityTypes.BOSSES).add(VampireEntities.lilith)
    }
}
