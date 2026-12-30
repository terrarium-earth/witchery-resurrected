package net.msrandom.witchery.werewolves.data

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.msrandom.witchery.entity.predicate.PlayerFormSubPredicate
import net.msrandom.witchery.entity.predicate.PlayerTraitSubPredicate
import net.msrandom.witchery.tags.CreatureTrait
import net.msrandom.witchery.tags.CreatureTraitPredicates
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.transformation.PlayerTrait
import net.msrandom.witchery.werewolves.entity.WerewolfVillagerSubPredicate
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.concurrent.CompletableFuture

class WerewolfCreatureTraitPredicateProvider(
    packOutput: PackOutput,
    lookupProvider: CompletableFuture<HolderLookup.Provider>
) :
    DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        val traits = provider.lookupOrThrow(PlayerTrait.REGISTRY.key())
        val forms = provider.lookupOrThrow(PlayerForm.REGISTRY)
        val predicates = builder(CreatureTrait.PREDICATES)

        predicates.add(
            WitcheryWerewolves.TRANSFORMED_LYCANTHROPE,
            CreatureTraitPredicates(
                EntityPredicate.Builder.entity().of(TRANSFORMED_LYCANTHROPE_ENTITY_TAG).build(),
                EntityPredicate.Builder.entity()
                    .subPredicate(PlayerFormSubPredicate(forms.getOrThrow(WitcheryWerewolves.TRANSFORMED_LYCANTHROPE_FORM_TAG)))
                    .build(),
            ),
            false,
        )

        predicates.add(
            WitcheryWerewolves.LYCANTHROPE,
            CreatureTraitPredicates(
                EntityPredicate.Builder.entity()
                    .subPredicate(PlayerTraitSubPredicate(traits.getOrThrow(LYCANTHROPE_TRAIT_TAG)))
                    .build(),
                EntityPredicate.Builder.entity()
                    .subPredicate(WerewolfVillagerSubPredicate())
                    .build(),
            ),
            false,
        )
    }

    override fun getName() = "Creature Trait Predicates"
}
