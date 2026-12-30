package net.msrandom.witchery.werewolves.rite.effect

import net.msrandom.witchery.werewolves.WitcheryWerewolves
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.rite.effect.RiteEffectType

object TransformationRiteSerializers : ContentRegistrar<RiteEffectType<*, *>>(RiteEffectType.REGISTRY, WitcheryWerewolves.MOD_ID) {
    init {
        register("wolf_curse", RiteEffectCurseOfTheWolf.Companion::TYPE)
    }
}
