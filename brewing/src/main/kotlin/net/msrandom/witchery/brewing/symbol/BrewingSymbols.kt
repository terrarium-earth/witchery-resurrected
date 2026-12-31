package net.msrandom.witchery.brewing.symbol

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.spell.SpellEffect

object BrewingSymbols : ContentRegistrar<SpellEffect>(SpellEffect.REGISTRY, WitcheryBrewing.MOD_ID) {
    @JvmStatic
    val endlessBrew by register("endless_brew") { LeonardUrnSpellEffect(0) }

    @JvmStatic
    val bottomlessBrew by register("bottomless_brew") { LeonardUrnSpellEffect(1) }

    @JvmStatic
    val boundlessBrew by register("boundless_brew") { LeonardUrnSpellEffect(2) }

    @JvmStatic
    val eternalBrew by register("eternal_brew") { LeonardUrnSpellEffect(3) }
}
