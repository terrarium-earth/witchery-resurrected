package net.msrandom.witchery.data

import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.util.random.SimpleWeightedRandomList
import net.minecraft.util.valueproviders.ConstantInt
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature
import net.minecraft.world.level.levelgen.feature.Feature
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer
import net.minecraft.world.level.levelgen.feature.foliageplacers.FancyFoliagePlacer
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer
import net.msrandom.witchery.block.BlockRowanLeaves
import net.msrandom.witchery.init.WitcheryWoodTypes
import net.msrandom.witchery.world.gen.feature.FancyWitchTrunkPlacer
import net.msrandom.witchery.world.gen.feature.WitcheryConfiguredFeatures
import java.util.OptionalInt

fun provideConfiguredFeatures(context: BootstrapContext<ConfiguredFeature<*, *>>) {
    // Based on oak
    fun createRowan(): ConfiguredFeature<TreeConfiguration, *> = ConfiguredFeature(
        Feature.TREE,
        TreeConfiguration.TreeConfigurationBuilder(
            BlockStateProvider.simple(WitcheryWoodTypes.ROWAN.log.defaultBlockState()),
            StraightTrunkPlacer(4, 8, 0),
            WeightedStateProvider(
                SimpleWeightedRandomList.builder<BlockState>()
                    .add(WitcheryWoodTypes.ROWAN.leaves.defaultBlockState(), 3)
                    .add(WitcheryWoodTypes.ROWAN.leaves.defaultBlockState().setValue(BlockRowanLeaves.HAS_BERRIES, true), 1)
            ),
            BlobFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0), 3),
            TwoLayersFeatureSize(1, 0, 1)
        ).ignoreVines().build()
    )

    // Based on fancy_oak
    fun createAlder(): ConfiguredFeature<TreeConfiguration, *> = ConfiguredFeature(
        Feature.TREE,
        TreeConfiguration.TreeConfigurationBuilder(
            BlockStateProvider.simple(WitcheryWoodTypes.ALDER.log.defaultBlockState()),
            FancyWitchTrunkPlacer(3, 6, 0, 0.5, 0.5),
            BlockStateProvider.simple(WitcheryWoodTypes.ALDER.leaves.defaultBlockState()),
            FancyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(4), 4),
            TwoLayersFeatureSize(0, 0, 0, OptionalInt.of(4))
        ).ignoreVines().build()
    )

    // Based on fancy_oak
    fun createHawthorn(): ConfiguredFeature<TreeConfiguration, *> = ConfiguredFeature(
        Feature.TREE,
        TreeConfiguration.TreeConfigurationBuilder(
            BlockStateProvider.simple(WitcheryWoodTypes.HAWTHORN.log.defaultBlockState()),
            FancyWitchTrunkPlacer(3, 8, 0, 1.2),
            BlockStateProvider.simple(WitcheryWoodTypes.HAWTHORN.leaves.defaultBlockState()),
            FancyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(4), 4),
            TwoLayersFeatureSize(0, 0, 0, OptionalInt.of(4))
        ).ignoreVines().build()
    )

    context.register(WitcheryConfiguredFeatures.ROWAN_TREE, createRowan())
    context.register(WitcheryConfiguredFeatures.ALDER_TREE, createAlder())
    context.register(WitcheryConfiguredFeatures.HAWTHORN_TREE, createHawthorn())
}
