package net.msrandom.witchery.vampires

import com.mojang.serialization.Codec
import net.msrandom.witchery.WitcheryResurrected

object VampiresConfig {
    @JvmField
    val CONFIG_MODULE = WitcheryResurrected.ROOT_CONFIG_MODULE[WitcheryVampires.MODULE_ID]["general"]()

    val hudShowVampireTargetBloodText by CONFIG_MODULE(false/*, side = Dist.CLIENT*/)
    val vampireHunterSpawnChance: Double by CONFIG_MODULE(Codec.doubleRange(0.0, 100.0), 1.0)
    val allowStakingVampires by CONFIG_MODULE(true)
    val allowVampireRitual by CONFIG_MODULE(true)
    val allowVampireQuests by CONFIG_MODULE(true)
    val vampireDeathItemKeepAliveMins: Double by CONFIG_MODULE(Codec.doubleRange(5.0, 30.0), 12.0)

    fun init() {
        CONFIG_MODULE.update()
    }
}
