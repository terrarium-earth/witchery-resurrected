package net.msrandom.witchery.world.gen.feature

import net.minecraft.core.registries.Registries
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.WitcheryResurrected

object WitcheryTrunkPlacerTypes : ContentRegistrar<TrunkPlacerType<*>>(Registries.TRUNK_PLACER_TYPE, WitcheryResurrected.MOD_ID) {
    @JvmStatic
    val fancyTrunkPlacer by register("fancy_trunk_placer") {
        TrunkPlacerType(FancyWitchTrunkPlacer.CODEC)
    }
}
