package net.msrandom.witchery.dreams.world

import net.minecraft.core.BlockPos
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.util.RandomSource
import net.minecraft.world.level.Level
import net.minecraft.world.level.levelgen.placement.PlacementContext
import net.minecraft.world.level.levelgen.placement.PlacementFilter
import net.minecraft.world.level.levelgen.placement.PlacementModifierType

class DimensionFilter(
    private val dimension: ResourceKey<Level>,
) : PlacementFilter() {
    override fun shouldPlace(
        context: PlacementContext,
        random: RandomSource,
        pos: BlockPos,
    ) = context.level.level.dimension() == dimension

    override fun type() = TYPE

    companion object {
        private val CODEC = ResourceKey.codec(Registries.DIMENSION)
            .fieldOf("dimension")
            .xmap(::DimensionFilter, DimensionFilter::dimension)

        @JvmField
        val TYPE = PlacementModifierType(::CODEC)
    }
}
