package net.msrandom.witchery.brewing.data

import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.advancements.critereon.MobEffectsPredicate
import net.minecraft.core.HolderLookup
import net.minecraft.data.PackOutput
import net.msrandom.witchery.brewing.actions.effects.BrewingEffects
import net.msrandom.witchery.brewing.block.BlockDisease
import net.msrandom.witchery.brewing.potion.BrewingPotions
import net.msrandom.witchery.data.SENSITIVE_TO_SMITE_TRAIT
import net.msrandom.witchery.entity.predicate.PlayerFormSubPredicate
import net.msrandom.witchery.entity.predicate.PlayerTraitSubPredicate
import net.msrandom.witchery.tags.CreatureTrait
import net.msrandom.witchery.tags.CreatureTraitPredicates
import net.msrandom.witchery.tags.WitcheryCreatureTraits
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.transformation.PlayerTrait
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.concurrent.CompletableFuture

class BrewingCreatureTraitPredicateProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) :
    DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        val traits = provider.lookupOrThrow(PlayerTrait.REGISTRY.key())
        val forms = provider.lookupOrThrow(PlayerForm.REGISTRY)

        val undead = CreatureTraitPredicates(
            EntityPredicate.Builder.entity()
                .effects(
                    MobEffectsPredicate.Builder.effects()
                        .and(BrewingPotions.undeadsCurse)
                )
                .build()
        )

        builder(CreatureTrait.PREDICATES)
            .add(
                BlockDisease.IMMUNE_TO_DISEASE,
                CreatureTraitPredicates(
                    EntityPredicate.Builder.entity().of(IMMUNE_TO_DISEASE_ENTITY_TAG).build(),
                    EntityPredicate.Builder.entity()
                        .subPredicate(PlayerTraitSubPredicate(traits.getOrThrow(IMMUNE_TO_DISEASE_TRAIT_TAG))).build(),
                    EntityPredicate.Builder.entity()
                        .subPredicate(PlayerFormSubPredicate(forms.getOrThrow(IMMUNE_TO_DISEASE_FORM_TAG))).build(),
                ),
                false,
            )
            .add(
                WitcheryCreatureTraits.UNDEAD,
                undead,
                false,
            )
            .add(
                WitcheryCreatureTraits.INVERTED_HEALING_AND_HARM,
                undead,
                false,
            )
            .add(
                WitcheryCreatureTraits.IGNORES_POISON_AND_REGEN,
                undead,
                false,
            )
            .add(
                SENSITIVE_TO_SMITE_TRAIT,
                undead,
                false,
            )
    }

    override fun getName() = "Creature Trait Predicates"
}
