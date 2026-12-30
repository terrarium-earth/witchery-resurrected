package net.msrandom.witchery.symbology

import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.util.intClampingCodec

object SymbologyConfig {
    val CONFIG_MODULE = WitcheryResurrected.ROOT_CONFIG_MODULE[WitcherySymbology.MODULE_ID]["general"]()

    val maxBranchStrokes: Int by CONFIG_MODULE(intClampingCodec(15, Int.MAX_VALUE), 15)

    fun init() {
        CONFIG_MODULE.update()
    }
}
