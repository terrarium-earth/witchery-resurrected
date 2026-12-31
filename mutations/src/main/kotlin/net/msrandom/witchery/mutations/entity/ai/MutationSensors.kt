package net.msrandom.witchery.mutations.entity.ai

import net.msrandom.witchery.mutations.WitcheryMutations
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.ai.sensing.TemptingSensor
import net.msrandom.kotlinutils.registry.ContentRegistrar

object MutationSensors : ContentRegistrar<SensorType<*>>(Registries.SENSOR_TYPE, WitcheryMutations.MOD_ID) {
    @JvmStatic
    val newtTemptations by registering {
        SensorType {
            TemptingSensor {
                it.`is`(NewtAi.NEWT_HEALING_ITEM)
            }
        }
    }

    @JvmStatic
    val orderedToSit by registering {
        SensorType(::OrderedToSitSensor)
    }

    @JvmStatic
    val owlAttackables by registering {
        SensorType(::OwlAttackablesSensor)
    }

    @JvmStatic
    val newtAttackables by registering {
        SensorType(::NewtAttackablesSensor)
    }
}
