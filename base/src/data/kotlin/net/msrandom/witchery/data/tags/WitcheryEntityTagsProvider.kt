package net.msrandom.witchery.data.tags

import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.EntityTypeTagsProvider
import net.minecraft.tags.EntityTypeTags
import net.minecraft.world.entity.EntityType
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.data.UNDEAD_ENTITY_TAG
import net.msrandom.witchery.init.WitcheryEntities
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.msrandom.witchery.item.brews.ItemLoveBrew
import net.msrandom.witchery.tags.FamiliarTags
import net.msrandom.witchery.tags.WitcheryCreatureTraits
import net.msrandom.witchery.tags.WitcheryTags
import net.neoforged.neoforge.common.Tags
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

class WitcheryEntityTagsProvider(
    output: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper?
) : EntityTypeTagsProvider(output, lookupProvider, WitcheryResurrected.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(WitcheryTags.BANISHABLE_DEMON_ENTITY).add(WitcheryEntities.demon)

        tag(WitcheryTags.DEMONIC_ENTITY).add(
            WitcheryEntities.demon,
            EntityType.GHAST,
            EntityType.BLAZE,
            EntityType.MAGMA_CUBE,
            EntityType.WITHER,
        )

        tag(WitcheryTags.DEMON_ENTITY).addTag(WitcheryTags.BANISHABLE_DEMON_ENTITY)

        tag(UNDEAD_ENTITY_TAG).addTag(EntityTypeTags.UNDEAD)
        tag(EntityTypeTags.INVERTED_HEALING_AND_HARM).addTag(WitcheryTags.DEMONIC_ENTITY)

        tag(WitcheryTags.CAN_NOT_BE_ENSLAVED).add(EntityType.WITCH).add(WitcheryEntities.ent)

        tag(FamiliarTags.CAN_BE_FAMILIAR).add(EntityType.CAT)
        tag(FamiliarTags.FAMILIAR_GRANTS_CURSE_MASTERY).add(EntityType.CAT)

        tag(Tags.EntityTypes.BOSSES).add(WitcheryEntities.hornedHuntsman)

        tag(ItemLoveBrew.LOVE_BREW_OVERRIDE).add(EntityType.PARROT)
    }
}
