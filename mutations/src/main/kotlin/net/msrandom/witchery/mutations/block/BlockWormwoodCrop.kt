package net.msrandom.witchery.mutations.block

import net.minecraft.world.level.block.state.properties.EnumProperty
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.util.StringRepresentable
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.block.BlockWitchCrop
import net.msrandom.witchery.util.isAir
import java.util.*

// TODO (release) canSurvive should check if block under is correct
@Suppress("DEPRECATION")
class BlockWormwoodCrop(properties: Properties) : BlockWitchCrop(properties) {
    companion object {
        private val STATE = EnumProperty.create("state", State::class.java)
    }

    init {
        registerDefaultState(stateDefinition.any().setValue(STATE, State.NONE))
    }

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
        return if (state.getValue(STATE) == State.BOTTOM) {
            Shapes.block()
        } else {
            super.getShape(state, level, pos, context)
        }
    }

    override fun updateShape(
        state: BlockState,
        facing: Direction,
        facingState: BlockState,
        level: LevelAccessor,
        currentPos: BlockPos,
        facingPos: BlockPos,
    ): BlockState {
        var defaultState = super.updateShape(state, facing, facingState, level, currentPos, facingPos)

        if (defaultState.block == this && isMaxAge(defaultState)) {
            if (level.getBlockState(currentPos.below()).block == this) {
                defaultState = defaultState.setValue(STATE, State.TOP)
            } else if (level.getBlockState(currentPos.above()).block == this) {
                defaultState = defaultState.setValue(STATE, State.BOTTOM)
            }
        }

        return defaultState
    }

    override fun growCrops(level: Level, pos: BlockPos, state: BlockState) {
        if (level.isClientSide) {
            return
        }

        if (!changeSize(level, pos, state)) {
            super.growCrops(level, pos, state)
        }
    }

    override fun randomTick(state: BlockState, serverLevel: ServerLevel, pos: BlockPos, random: RandomSource) {
        super.randomTick(state, serverLevel, pos, random)

        if (serverLevel.getRawBrightness(pos.above(), 0) >= 9) {
            changeSize(serverLevel, pos, state)
        }
    }

    private fun changeSize(world: Level, pos: BlockPos, state: BlockState): Boolean {
        if (state.getValue(STATE) == State.NONE) {
            val age = getAge(state)
            if (age >= maxAge) {
                val blockBelow = world.getBlockState(pos.below()).block
                if (blockBelow !== this && world.isAir(pos.above())) {
                    world.setBlock(pos, state.setValue(STATE, State.BOTTOM), 3)
                    world.setBlock(pos.above(), defaultBlockState().setValue(STATE, State.TOP), 3)
                    return true
                }
            }
        }
        return false
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)

        builder.add(STATE)
    }

    enum class State : StringRepresentable {
        NONE, BOTTOM, TOP;

        override fun getSerializedName() = name.lowercase()
    }
}
