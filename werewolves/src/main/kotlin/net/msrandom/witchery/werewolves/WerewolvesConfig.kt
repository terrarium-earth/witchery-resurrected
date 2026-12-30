package net.msrandom.witchery.werewolves

import net.msrandom.kotlinutils.config.ConfigModule
import net.msrandom.kotlinutils.features.FeatureConfigEntry
import net.msrandom.witchery.WitcheryResurrected

object WerewolvesConfig {
    private val CONFIG_MODULE = WitcheryResurrected.ROOT_CONFIG_MODULE[WitcheryWerewolves.MODULE_ID]["general"]()

    @JvmStatic
    val allowPlayerToPlayerWolfInfection by CONFIG_MODULE(true)

    @JvmStatic
    val enchantableWolfArmor by CONFIG_MODULE(
        FeatureConfigEntry.CODEC,
        FeatureConfigEntry.Default,
        changeLevel = ConfigModule.ChangeLevel.RELOADABLE_DATA,
    )

    fun init() {
        CONFIG_MODULE.update()
    }
}
