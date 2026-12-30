package net.msrandom.witchery.init

import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.cauldron.RecipeCauldronRitual
import net.msrandom.witchery.cauldron.TriggeredCauldronRitual

object WitcheryCauldronRitualTypes : ContentRegistrar<TriggeredCauldronRitual<*>>(TriggeredCauldronRitual.REGISTRY, WitcheryResurrected.MOD_ID) {
    val recipe by registering { RecipeCauldronRitual }
}
