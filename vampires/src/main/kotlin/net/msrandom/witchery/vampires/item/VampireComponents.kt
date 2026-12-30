package net.msrandom.witchery.vampires.item

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.Registries
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.util.intClampingCodec

object VampireComponents : ContentRegistrar<DataComponentType<*>>(Registries.DATA_COMPONENT_TYPE, WitcheryVampires.MOD_ID) {
    @JvmStatic
    val level: DataComponentType<Int> by register("immortal_observations_level") {
        DataComponentType.builder<Int>().persistent(intClampingCodec(0, 9)).build()
    }

    @JvmStatic
    val bloodReserve: DataComponentType<Int> by register("blood_reserve") {
        DataComponentType.builder<Int>().persistent(intClampingCodec(0, 250)).build()
    }
}
