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
    val ease by register("ease", ::EaseSpellEffect)

    @JvmStatic
    val foul by register("foul", ::FoulSpellEffect)

    @JvmStatic
    val immure by register("immure", ::ImmureSpellEffect)

    @JvmStatic
    val combust by register("combust", ::CombustSpellEffect)

    @JvmStatic
    val light by register("light", ::LightSpellEffect)

    @JvmStatic
    val meliorate by register("meliorate", ::MeliorateSpellEffect)

    @JvmStatic
    val smother by register("smother", ::SmotherSpellEffect)

    @JvmStatic
    val ward by register("ward", ::WardSpellEffect)

    @JvmStatic
    val daze by register("daze", ::DazeSpellEffect)
}
