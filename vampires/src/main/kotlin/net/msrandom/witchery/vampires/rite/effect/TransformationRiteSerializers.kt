package net.msrandom.witchery.vampires.rite.effect

import net.msrandom.witchery.vampires.WitcheryVampires
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.rite.effect.RiteEffectType

object TransformationRiteSerializers : ContentRegistrar<RiteEffectType<*, *>>(RiteEffectType.REGISTRY, WitcheryVampires.MOD_ID) {
    init {
        register("vampirism_curse_removal", RiteEffectRemoveVampirism::TYPE)
    }
}
