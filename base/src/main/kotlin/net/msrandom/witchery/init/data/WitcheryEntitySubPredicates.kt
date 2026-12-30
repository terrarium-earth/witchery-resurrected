package net.msrandom.witchery.init.data

import com.mojang.serialization.MapCodec
import net.minecraft.advancements.critereon.EntitySubPredicate
import net.minecraft.core.registries.Registries
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.entity.predicate.CreatureTraitSubPredicate
import net.msrandom.witchery.entity.predicate.CurseSubPredicate
import net.msrandom.witchery.entity.predicate.EntityCompositeSubPredicate
import net.msrandom.witchery.entity.predicate.FamiliarPresentSubPredicate
import net.msrandom.witchery.entity.predicate.PlayerFormSubPredicate
import net.msrandom.witchery.entity.predicate.PlayerTraitSubPredicate

object WitcheryEntitySubPredicates : ContentRegistrar<MapCodec<out EntitySubPredicate>>(Registries.ENTITY_SUB_PREDICATE_TYPE, WitcheryResurrected.MOD_ID) {
    @JvmStatic
    val playerForm = register("player_form", PlayerFormSubPredicate::CODEC)

    @JvmStatic
    val playerTrait = register("player_trait", PlayerTraitSubPredicate::CODEC)

    @JvmStatic
    val creatureTrait = register("creature_trait", CreatureTraitSubPredicate::CODEC)

    @JvmStatic
    val cursed = register("cursed", CurseSubPredicate::CODEC)

    @JvmStatic
    val familiarPresent = register("familiar_present", FamiliarPresentSubPredicate::CODEC)

    @JvmStatic
    val or = register("or", EntityCompositeSubPredicate.Or::CODEC)

    @JvmStatic
    val and = register("and", EntityCompositeSubPredicate.And::CODEC)

    @JvmStatic
    val not = register("not", EntityCompositeSubPredicate.Not::CODEC)
}
