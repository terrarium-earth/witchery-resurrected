package net.msrandom.witchery.init

import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.spell.*

object WitcherySpellEffects : ContentRegistrar<SpellEffect>(SpellEffect.REGISTRY, WitcheryResurrected.MOD_ID) {
    @JvmStatic
    val cloy by register("cloy", ::CloySpellEffect)

    @JvmStatic
    val deprive by register("deprive", ::DepriveSpellEffect)

    @JvmStatic
    val repel by register("repel", ::RepelSpellEffect)

    @JvmStatic
    val hinder by register("hinder", ::HinderSpellEffect)

    @JvmStatic
    val rot by register("rot", ::RotSpellEffect)

    @JvmStatic
    val reel by register("reel", ::ReelSpellEffect)
}
