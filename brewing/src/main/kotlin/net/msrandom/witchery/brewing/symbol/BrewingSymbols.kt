package net.msrandom.witchery.brewing.symbol

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.spell.SpellEffect

object BrewingSymbols : ContentRegistrar<SpellEffect>(SpellEffect.REGISTRY, WitcheryBrewing.MOD_ID) {
    @JvmStatic
    val caelum by register("caelum") { LeonardUrnSpellEffect(0) }

    @JvmStatic
    val baratrum by register("baratrum") { LeonardUrnSpellEffect(1) }

    @JvmStatic
    val ortus by register("ortus") { LeonardUrnSpellEffect(2) }

    @JvmStatic
    val occasus by register("occasus") { LeonardUrnSpellEffect(3) }
}
