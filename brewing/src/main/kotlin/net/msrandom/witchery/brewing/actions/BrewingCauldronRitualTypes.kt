package net.msrandom.witchery.brewing.actions

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.brewing.actions.effects.CombustionBrewEffect
import net.msrandom.witchery.brewing.actions.effects.EndlessWaterBrewEffect
import net.msrandom.witchery.brewing.actions.effects.SummonLeonardBrewEffect
import net.msrandom.witchery.cauldron.TriggeredCauldronRitual

object BrewingCauldronRitualTypes : ContentRegistrar<TriggeredCauldronRitual<*>>(TriggeredCauldronRitual.REGISTRY, WitcheryBrewing.MOD_ID) {
    @JvmStatic
    val dispersed by register("dispersed") {
        TriggerRitualBrewAction.Ritual
    }

    @JvmStatic
    val entity by register("entity") {
        TriggerEntityRitualBrewAction.Ritual
    }

    @JvmStatic
    val summonLeonard by register("summon_leonard") {
        SummonLeonardBrewEffect.Ritual
    }
}
