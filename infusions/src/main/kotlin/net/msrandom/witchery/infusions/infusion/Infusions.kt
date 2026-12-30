package net.msrandom.witchery.infusions.infusion

import net.msrandom.witchery.infusions.WitcheryInfusions
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue

object Infusions : ContentRegistrar<Infusion>(Infusion.REGISTRY, WitcheryInfusions.MOD_ID) {
    @JvmStatic
    val light by register("light", ::LightInfusion)

    @JvmStatic
    val overworld by register("overworld", ::OverworldInfusion)

    @JvmStatic
    val otherwhere by register("otherwhere", ::OtherwhereInfusion)

    @JvmStatic
    val infernal by register("infernal", ::InfernalInfusion)
}
