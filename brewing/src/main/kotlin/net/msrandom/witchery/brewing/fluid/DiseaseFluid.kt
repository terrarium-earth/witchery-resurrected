package net.msrandom.witchery.brewing.fluid

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.material.Fluid
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.brewing.block.BrewingBlocks

class DiseaseFluid : Fluid() {
    override fun getBucket(): Item = Items.AIR

    override fun canBeReplacedWith(
        state: FluidState,
        level: BlockGetter,
        pos: BlockPos,
        fluid: Fluid,
        direction: Direction
    ) = true

    override fun getFlow(
        blockReader: BlockGetter,
        pos: BlockPos,
        fluidState: FluidState
    ): Vec3 = Vec3.ZERO

    override fun getTickDelay(level: LevelReader) = 5

    override fun getExplosionResistance() = 100f

    override fun getHeight(
        state: FluidState,
        level: BlockGetter,
        pos: BlockPos,
    ) = getOwnHeight(state)

    override fun getOwnHeight(state: FluidState) = HEIGHT

    override fun createLegacyBlock(state: FluidState): BlockState = BrewingBlocks.disease.defaultBlockState()

    override fun isSource(state: FluidState) = true

    override fun getAmount(state: FluidState) = 1

    override fun getShape(
        state: FluidState,
        level: BlockGetter,
        pos: BlockPos
    ): VoxelShape = SHAPE

    override fun getFluidType() = BrewingFluids.diseaseType

    private companion object {
        private const val HEIGHT = 0.11111111f
        private val SHAPE = Shapes.box(0.0, 0.0, 0.0, 0.0, HEIGHT.toDouble(), 0.0)
    }
}
