package net.msrandom.witchery.world.gen.feature

import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature
import net.msrandom.witchery.WitcheryResurrected

object WitcheryConfiguredFeatures {
    @JvmField
    val ROWAN_TREE = tree("rowan")

    @JvmField
    val ALDER_TREE = tree("alder")

    @JvmField
    val HAWTHORN_TREE = tree("hawthorn")

    private fun tree(name: String): ResourceKey<ConfiguredFeature<*, *>> =
        ResourceKey.create(
            Registries.CONFIGURED_FEATURE,
            WitcheryResurrected.identifier(name)
        )
}
