package net.msrandom.witchery.vampires.data

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.minecraft.data.tags.TagsProvider
import net.minecraft.tags.TagKey
import net.msrandom.witchery.data.IGNORES_POISON_AND_REGEN_TRAIT_TAG
import net.msrandom.witchery.data.INVERTED_HEALING_AND_HARM_TRAIT_TAG
import net.msrandom.witchery.data.SENSITIVE_TO_SMITE_TRAIT_TAG
import net.msrandom.witchery.data.UNDEAD_TRAIT_TAG
import net.msrandom.witchery.tags.WitcheryCreatureTraits
import net.msrandom.witchery.transformation.PlayerTrait
import net.msrandom.witchery.vampires.VampireTags
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits
import net.neoforged.neoforge.common.data.ExistingFileHelper
import java.util.concurrent.CompletableFuture

@JvmField
val VAMPIRE_TRAIT_TAG: TagKey<PlayerTrait> = TagKey.create(PlayerTrait.REGISTRY.key(), WitcheryVampires.identifier("vampire"))

class VampiresTraitTagsProvider(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>,
    existingFileHelper: ExistingFileHelper?
) : TagsProvider<PlayerTrait>(packOutput, PlayerTrait.REGISTRY.key(), lookupProvider, WitcheryVampires.MOD_ID, existingFileHelper) {
    override fun addTags(provider: HolderLookup.Provider) {
        tag(UNDEAD_TRAIT_TAG).addTag(VAMPIRE_TRAIT_TAG)
        tag(VAMPIRE_TRAIT_TAG).add(VampiresPlayerTraits.vampirism.key!!)

        tag(INVERTED_HEALING_AND_HARM_TRAIT_TAG).add(VampiresPlayerTraits.vampirism.key!!)
        tag(IGNORES_POISON_AND_REGEN_TRAIT_TAG).add(VampiresPlayerTraits.vampirism.key!!)
        tag(SENSITIVE_TO_SMITE_TRAIT_TAG).add(VampiresPlayerTraits.vampirism.key!!)

        tag(WitcheryCreatureTraits.NO_VAMPIRIC_POPPET).add(VampiresPlayerTraits.vampirism.key!!)
    }
}
