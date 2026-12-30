package net.msrandom.witchery.brewing.fluid

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.material.Fluid
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.msrandom.witchery.brewing.block.GasBrewBlock
import net.msrandom.witchery.brewing.block.entity.BrewingTileEntities.gasBrew
import java.util.EnumMap

class GasBrewFluid : Fluid() {
    override fun tick(level: Level, pos: BlockPos, state: FluidState) {
        val initialExtent = state.getValue(GasBrewBlock.EXTENT)

        val gasEntity = gasBrew.getBlockEntity(level, pos)

        if (gasEntity == null) {
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState())
            return
        }

        val maxDistance = gasEntity.expansion
        val nextExtent = (initialExtent + 1).coerceAtMost(maxDistance)

        if (!gasEntity.update()) {
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState())
            return
        }

        val random = level.random

        if (initialExtent >= maxDistance) {
            if (gasEntity.duration != 0) {
                if (gasEntity.duration <= 0 || random.nextInt(gasEntity.duration) != 0) {
                    level.scheduleTick(pos, this, getTickDelay(level))
                    return
                }
            }
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState())
            return
        }

        val expansionProbabilities = EnumMap<Direction, Double>(Direction::class.java)

        expansionProbabilities[Direction.UP] = 0.2
        expansionProbabilities[Direction.DOWN] = 0.4

        for (direction in Direction.Plane.HORIZONTAL) {
            expansionProbabilities[direction] = 0.8
        }

        var expanded = false
        for ((direction, probability) in expansionProbabilities) {
            if (random.nextDouble() >= probability) {
                continue
            }

            val n = pos.relative(direction)
            val block = level.getBlockState(n)

            if (!block.isAir && !block.`is`(Blocks.SNOW)) {
                continue
            }

            val blockSetResult = level.setBlock(
                n,
                defaultFluidState().setValue(GasBrewBlock.EXTENT, nextExtent).createLegacyBlock(),
                Block.UPDATE_ALL,
            )

            if (!blockSetResult) {
                continue
            }

            val newGas = gasBrew.getBlockEntity(level, n)
            newGas!!.copy(gasEntity)
            expanded = true
        }

        if (expanded) {
            level.setBlock(
                pos,
                defaultFluidState().setValue(GasBrewBlock.EXTENT, nextExtent).createLegacyBlock(),
                Block.UPDATE_ALL
            )
        }

        level.scheduleTick(pos, this, getTickDelay(level))
    }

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

    override fun getExplosionResistance() = 0f

    override fun getHeight(
        state: FluidState,
        level: BlockGetter,
        pos: BlockPos,
    ) = 1f

    override fun getOwnHeight(state: FluidState) = 1f

    override fun createLegacyBlock(state: FluidState): BlockState = BrewingBlocks.gasBrew.defaultBlockState().setValue(GasBrewBlock.EXTENT, getAmount(state))

    override fun isSource(state: FluidState) = true

    override fun getAmount(state: FluidState): Int = state.getValue(GasBrewBlock.EXTENT)

    override fun getShape(
        state: FluidState,
        level: BlockGetter,
        pos: BlockPos
    ): VoxelShape = Shapes.block()

    override fun createFluidStateDefinition(builder: StateDefinition.Builder<Fluid?, FluidState?>) {
        super.createFluidStateDefinition(builder)
        builder.add(GasBrewBlock.EXTENT)
    }

    override fun getFluidType() = BrewingFluids.gasBrewType
}
