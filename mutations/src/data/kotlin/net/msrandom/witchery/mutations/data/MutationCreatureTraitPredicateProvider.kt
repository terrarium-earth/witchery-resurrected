package net.msrandom.witchery.mutations.data

import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.advancements.critereon.MinMaxBounds
import net.minecraft.advancements.critereon.SlimePredicate
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.msrandom.witchery.mutations.block.BlockCritterSnare
import net.msrandom.witchery.tags.CreatureTrait
import net.msrandom.witchery.tags.CreatureTraitPredicates
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.concurrent.CompletableFuture

class MutationCreatureTraitPredicateProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) :
    DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        builder(CreatureTrait.PREDICATES)
            .add(
                BlockCritterSnare.CAN_BE_ENSNARED,
                CreatureTraitPredicates(
                    EntityPredicate.Builder().of(BlockCritterSnare.CAN_BE_TRIVIALLY_ENSNARED_TAG).build(),
                    EntityPredicate.Builder()
                        .subPredicate(SlimePredicate(MinMaxBounds.Ints.atMost(1)))
                        .build(),
                ),
                false,
            )
    }

    override fun getName() = "Creature Trait Predicate Provider"
}
