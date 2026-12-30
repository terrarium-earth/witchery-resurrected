package net.msrandom.witchery.data

import net.minecraft.advancements.critereon.EntityPredicate
import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.tags.EntityTypeTags
import net.minecraft.tags.TagKey
import net.minecraft.world.entity.EntityType
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.entity.predicate.PlayerFormSubPredicate
import net.msrandom.witchery.entity.predicate.PlayerTraitSubPredicate
import net.msrandom.witchery.tags.CreatureTrait
import net.msrandom.witchery.tags.CreatureTraitPredicates
import net.msrandom.witchery.tags.WitcheryCreatureTraits
import net.msrandom.witchery.transformation.PlayerForm
import net.msrandom.witchery.transformation.PlayerTrait
import net.neoforged.neoforge.common.data.DataMapProvider
import java.util.concurrent.CompletableFuture

@JvmField
val SENSITIVE_TO_SMITE_TRAIT = CreatureTrait.key(WitcheryResurrected.identifier("sensitive_to_smite"))

@JvmField
val DISALLOW_POPPETS_FORM_TAG: TagKey<PlayerForm> = TagKey.create(PlayerForm.REGISTRY, WitcheryResurrected.identifier("disallow_poppets"))

@JvmField
val DISALLOW_POPPETS_TRAIT_TAG: TagKey<PlayerTrait> = TagKey.create(PlayerTrait.REGISTRY.key(), WitcheryResurrected.identifier("disallow_poppets"))

@JvmField
val UNDEAD_TRAIT_TAG: TagKey<PlayerTrait> = TagKey.create(PlayerTrait.REGISTRY.key(), WitcheryResurrected.identifier("undead"))

@JvmField
val UNDEAD_ENTITY_TAG: TagKey<EntityType<*>> = TagKey.create(Registries.ENTITY_TYPE, WitcheryResurrected.identifier("undead"))

@JvmField
val IGNORES_POISON_AND_REGEN_TRAIT_TAG: TagKey<PlayerTrait> = TagKey.create(PlayerTrait.REGISTRY.key(), WitcheryResurrected.identifier("ignores_poison_and_regen"))

@JvmField
val INVERTED_HEALING_AND_HARM_TRAIT_TAG: TagKey<PlayerTrait> = TagKey.create(PlayerTrait.REGISTRY.key(), WitcheryResurrected.identifier("inverted_healing_and_harm"))

@JvmField
val SENSITIVE_TO_SMITE_TRAIT_TAG: TagKey<PlayerTrait> = TagKey.create(PlayerTrait.REGISTRY.key(), WitcheryResurrected.identifier("sensitive_to_smite"))

class CreatureTraitProvider(packOutput: PackOutput, lookupProvider: CompletableFuture<HolderLookup.Provider>) : DataMapProvider(packOutput, lookupProvider) {
    override fun gather(provider: HolderLookup.Provider) {
        val forms = provider.lookupOrThrow(PlayerForm.REGISTRY)
        val traits = provider.lookupOrThrow(PlayerTrait.REGISTRY.key())
        val predicates = builder(CreatureTrait.PREDICATES)

        predicates.add(
            WitcheryCreatureTraits.UNDEAD,
            CreatureTraitPredicates(
                EntityPredicate.Builder.entity().of(UNDEAD_ENTITY_TAG).build(),
                EntityPredicate.Builder.entity().subPredicate(PlayerTraitSubPredicate(traits.getOrThrow(UNDEAD_TRAIT_TAG))).build(),
            ),
            false,
        )

        predicates.add(
            WitcheryCreatureTraits.DISALLOW_POPPETS,
            CreatureTraitPredicates(
                EntityPredicate.Builder.entity().subPredicate(PlayerFormSubPredicate(forms.getOrThrow(DISALLOW_POPPETS_FORM_TAG))).build(),
                EntityPredicate.Builder.entity().subPredicate(PlayerTraitSubPredicate(traits.getOrThrow(DISALLOW_POPPETS_TRAIT_TAG))).build(),
            ),
            false,
        )

        predicates.add(
            WitcheryCreatureTraits.IGNORES_POISON_AND_REGEN,
            CreatureTraitPredicates(
                EntityPredicate.Builder.entity().subPredicate(PlayerTraitSubPredicate(traits.getOrThrow(IGNORES_POISON_AND_REGEN_TRAIT_TAG))).build(),
            ),
            false,
        )

        predicates.add(
            WitcheryCreatureTraits.INVERTED_HEALING_AND_HARM,
            CreatureTraitPredicates(
                EntityPredicate.Builder.entity().subPredicate(PlayerTraitSubPredicate(traits.getOrThrow(INVERTED_HEALING_AND_HARM_TRAIT_TAG))).build(),
            ),
            false,
        )

        predicates.add(
            SENSITIVE_TO_SMITE_TRAIT,
            CreatureTraitPredicates(
                EntityPredicate.Builder.entity().subPredicate(PlayerTraitSubPredicate(traits.getOrThrow(SENSITIVE_TO_SMITE_TRAIT_TAG))).build(),
            ),
            false,
        )
    }

    override fun getName() = "Creature Trait Predicates"

    companion object {
        fun bootstrap(context: BootstrapContext<CreatureTrait>) {
            context.register(WitcheryCreatureTraits.UNDEAD, CreatureTrait(EntityTypeTags.UNDEAD))
            context.register(WitcheryCreatureTraits.IGNORES_POISON_AND_REGEN, CreatureTrait(EntityTypeTags.IGNORES_POISON_AND_REGEN))
            context.register(WitcheryCreatureTraits.INVERTED_HEALING_AND_HARM, CreatureTrait(EntityTypeTags.INVERTED_HEALING_AND_HARM))
            context.register(SENSITIVE_TO_SMITE_TRAIT, CreatureTrait(EntityTypeTags.SENSITIVE_TO_SMITE))
            context.register(WitcheryCreatureTraits.DISALLOW_POPPETS, CreatureTrait())
        }
    }
}
