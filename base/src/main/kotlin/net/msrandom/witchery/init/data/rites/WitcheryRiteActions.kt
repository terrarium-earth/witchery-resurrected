package net.msrandom.witchery.init.data.rites

import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.rite.KeepRiteAction
import net.msrandom.witchery.rite.RiteAction
import net.msrandom.witchery.rite.SetLocationRiteAction

object WitcheryRiteActions : ContentRegistrar<RiteAction>(RiteAction.REGISTRY, WitcheryResurrected.MOD_ID) {
    init {
        register("keep") { KeepRiteAction }
        register("set_location") { SetLocationRiteAction }
    }
}
