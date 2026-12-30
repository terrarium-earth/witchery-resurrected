package net.msrandom.witchery.vampires.data

import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.core.HolderLookup
import net.minecraft.core.HolderSet
import net.minecraft.data.PackOutput
import net.msrandom.witchery.dreams.block.entity.TileEntityDreamWeaver
import net.msrandom.witchery.entity.predicate.PlayerTraitSubPredicate
import net.msrandom.witchery.tags.CreatureTrait
import net.msrandom.witchery.tags.CreatureTraitPredicates
import net.msrandom.witchery.transformation.PlayerTrait
import net.msrandom.witchery.vampires.VampireTags
import net.msrandom.witchery.vampires.data.tags.VAMPIRE_ENTITY_TAG
import net.msrandom.witchery.vampires.traits.VampiresPlayerTraits
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.concurrent.CompletableFuture

class VampiresCreatureTraitPredicateProvider(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>
) :
    DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        val traits = provider.lookupOrThrow(PlayerTrait.REGISTRY.key())

        builder(CreatureTrait.PREDICATES)
            .add(
                VampireTags.VAMPIRE,
                CreatureTraitPredicates(
                    EntityPredicate.Builder.entity().of(VAMPIRE_ENTITY_TAG).build(),
                    EntityPredicate.Builder.entity()
                        .subPredicate(PlayerTraitSubPredicate(traits.getOrThrow(VAMPIRE_TRAIT_TAG))).build(),
                ),
                false,
            )
            .add(
                TileEntityDreamWeaver.NIGHT_CREATURE,
                CreatureTraitPredicates(
                    EntityPredicate.Builder.entity()
                        .subPredicate(PlayerTraitSubPredicate(HolderSet.direct(VampiresPlayerTraits.vampirism)))
                        .build(),
                ),
                false,
            )
    }

    override fun getName() = "Creature Trait Predicates"
}
