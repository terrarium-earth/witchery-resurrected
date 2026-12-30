package net.msrandom.witchery.init.data.rites

import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.rite.RiteRequirement
import net.msrandom.witchery.rite.RiteRequirementPredicate

object WitcheryRiteRequirements : ContentRegistrar<RiteRequirementPredicate>(RiteRequirement.PREDICATE_REGISTRY, WitcheryResurrected.MOD_ID) {
    val night by register("night") { RiteRequirementPredicate { world, _ -> !world.isDay } }
    val thunder by register("thunder") { RiteRequirementPredicate { world, _ -> world.isThundering } }
    val overworld by register("overworld") { RiteRequirementPredicate { world, _ -> world.dimensionType().bedWorks() } }
}
