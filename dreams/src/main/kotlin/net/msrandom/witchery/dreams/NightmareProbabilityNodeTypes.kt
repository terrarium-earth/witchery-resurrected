package net.msrandom.witchery.dreams

import net.msrandom.kotlinutils.registry.ContentRegistrar

object NightmareProbabilityNodeTypes : ContentRegistrar<VariableNightmareProbabilityFactor.Type<*>>(VariableNightmareProbabilityFactor.Type.REGISTRY, WitcheryDreams.MOD_ID) {
    val countLocations by registering(VariableNightmareProbabilityFactor.CountLocations::TYPE)

    val itemUsed by registering(VariableNightmareProbabilityFactor.ItemUsed::TYPE)

    val sleepingPlayer by registering {
        VariableNightmareProbabilityFactor.SleepingPlayer.Type
    }

    val stat by registering {
        VariableNightmareProbabilityFactor.StatValue.Type
    }
}
