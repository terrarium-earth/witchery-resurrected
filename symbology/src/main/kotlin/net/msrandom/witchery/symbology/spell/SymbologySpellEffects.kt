package net.msrandom.witchery.symbology.spell

import net.msrandom.witchery.symbology.WitcherySymbology
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.spell.SpellEffect

object SymbologySpellEffects : ContentRegistrar<SpellEffect>(SpellEffect.REGISTRY, WitcherySymbology.MOD_ID) {
    @JvmStatic
    val pluck by register("pluck", ::PluckSpellEffect)

    @JvmStatic
    val spout by register("spout", ::SpoutSpellEffect)

    @JvmStatic
    val unseal by register("unseal", ::UnsealSpellEffect)

    @JvmStatic
    val butcher by register("butcher", ::ButcherSpellEffect)

    @JvmStatic
    val temper by register("temper", ::TemperSpellEffect)

    @JvmStatic
    val seal by register("seal", ::SealSpellEffect)

    @JvmStatic
    val maim by register("maim", ::MaimSpellEffect)

    @JvmStatic
    val dredge by register("dredge", ::DredgeSpellEffect)

    @JvmStatic
    val sap by register("sap", ::SapSpellEffect)

    @JvmStatic
    val rouse by register("rouse", ::EaseSpellEffect)

    @JvmStatic
    val debase by register("debase", ::FoulSpellEffect)

    @JvmStatic
    val exploit by register("exploit", ::ImmureSpellEffect)

    @JvmStatic
    val combust by register("combust", ::CombustSpellEffect)

    @JvmStatic
    val gleam by register("gleam", ::GleamSpellEffect)

    @JvmStatic
    val parch by register("parch", ::MeliorateSpellEffect)

    @JvmStatic
    val smother by register("smother", ::SmotherSpellEffect)

    @JvmStatic
    val ward by register("ward", ::WardSpellEffect)

    @JvmStatic
    val daze by register("daze", ::DazeSpellEffect)
}
