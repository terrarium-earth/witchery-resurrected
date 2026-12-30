package net.msrandom.witchery.werewolves.data

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.TagsProvider
import net.minecraft.tags.TagKey
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.brewing.block.BlockDisease
import net.msrandom.witchery.brewing.data.IMMUNE_TO_DISEASE_TRAIT_TAG
import net.msrandom.witchery.tags.WitcheryCreatureTraits
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.transformation.PlayerTrait
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerForms
import net.msrandom.witchery.werewolves.traits.WerewolvesPlayerTraits
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

@JvmField
val LYCANTHROPE_TRAIT_TAG: TagKey<PlayerTrait> = TagKey.create(PlayerTrait.REGISTRY.key(), WitcheryWerewolves.identifier("lycanthrope"))

class WerewolvesPlayerTraitTagsProvider(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper,
) : TagsProvider<PlayerTrait>(packOutput, PlayerTrait.REGISTRY.key(), lookupProvider, WitcheryWerewolves.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(LYCANTHROPE_TRAIT_TAG).add(WerewolvesPlayerTraits.lycanthropy.key!!)
        tag(IMMUNE_TO_DISEASE_TRAIT_TAG).addTag(LYCANTHROPE_TRAIT_TAG)
    }
}
