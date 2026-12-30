package net.msrandom.witchery.infusions.rite

import net.msrandom.witchery.infusions.WitcheryInfusions
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.rite.effect.RiteEffectType

object InfusionsRiteEffectSerializers : ContentRegistrar<RiteEffectType<*, *>>(RiteEffectType.REGISTRY, WitcheryInfusions.MOD_ID) {
    init {
        register("infusion_charging", RiteEffectInfusionRecharge::TYPE)
        register("infuse_player", RiteEffectInfusePlayers::TYPE)
    }
}
