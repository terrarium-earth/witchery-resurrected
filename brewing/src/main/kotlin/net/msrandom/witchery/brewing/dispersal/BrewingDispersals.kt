package net.msrandom.witchery.brewing.dispersal

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.msrandom.witchery.brewing.dispersal.triggered.TriggeredDispersal
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected

object BrewingDispersals : ContentRegistrar<Dispersal>(Dispersal.REGISTRY, WitcheryBrewing.MOD_ID) {
    val instant by register("instant", ::InstantDispersal)
    val liquid by register("liquid", ::LiquidDispersal)
    val gas by register("gas", ::GasDispersal)
    val triggered by register("triggered", ::TriggeredDispersal)
}
