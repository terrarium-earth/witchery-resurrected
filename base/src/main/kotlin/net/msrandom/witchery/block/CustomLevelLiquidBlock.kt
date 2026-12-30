package net.msrandom.witchery.block

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.BucketPickup
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.minecraft.world.level.material.FluidState
import net.minecraft.world.level.pathfinder.PathComputationType
import net.minecraft.world.level.storage.loot.LootParams
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.neoforged.neoforge.fluids.BaseFlowingFluid
import net.neoforged.neoforge.fluids.FluidInteractionRegistry
import kotlin.math.min

abstract class CustomLevelLiquidBlock(private val sourceFluid: Fluid, properties: Properties) : Block(properties), BucketPickup {
    private val stateCache = mutableListOf<FluidState>()

    protected abstract val levelProperty: IntegerProperty

    init {
        this.stateCache.add(sourceFluid.getSource(false))

        for (i in 1..<sourceFluid.maxLevel) {
            this.stateCache.add(sourceFluid.getFlowing(sourceFluid.maxLevel - i, false))
        }

        this.stateCache.add(sourceFluid.getFlowing(sourceFluid.maxLevel, true))
        this.registerDefaultState(this.stateDefinition.any().setValue(this.levelProperty, 0))
    }

    override fun getCollisionShape(
        state: BlockState,
        level: BlockGetter,
        pos: BlockPos,
        context: CollisionContext
    ): VoxelShape {
        if (!context.isAbove(STABLE_SHAPE, pos, true)) {
            return Shapes.empty()
        }

        if (state.getValue(this.levelProperty) != 0) {
            return Shapes.empty()
        }

        if (!context.canStandOnFluid(level.getFluidState(pos.above()), state.fluidState)) {
            return Shapes.empty()
        }

        return STABLE_SHAPE
    }

    override fun isRandomlyTicking(state: BlockState) = state.fluidState.isRandomlyTicking

    override fun randomTick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
        state.fluidState.randomTick(level, pos, random)
    }

    override fun propagatesSkylightDown(state: BlockState, reader: BlockGetter, pos: BlockPos): Boolean {
        return false
    }

    override fun isPathfindable(state: BlockState, pathComputationType: PathComputationType): Boolean {
        return true
    }

    override fun getFluidState(state: BlockState) = this.stateCache[state.getValue(this.levelProperty)]

    override fun skipRendering(state: BlockState, adjacentBlockState: BlockState, side: Direction): Boolean {
        return adjacentBlockState.fluidState.type.isSame(this.sourceFluid)
    }

    override fun getRenderShape(state: BlockState): RenderShape {
        return RenderShape.INVISIBLE
    }

    override fun getDrops(state: BlockState, params: LootParams.Builder): MutableList<ItemStack?> {
        return mutableListOf()
    }

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
        return Shapes.empty()
    }

    override fun onPlace(state: BlockState, level: Level, pos: BlockPos, oldState: BlockState, isMoving: Boolean) {
        if (!FluidInteractionRegistry.canInteract(level, pos)) {
            level.scheduleTick(pos, state.fluidState.type, this.sourceFluid.getTickDelay(level))
        }
    }

    override fun updateShape(
        state: BlockState,
        facing: Direction,
        facingState: BlockState,
        level: LevelAccessor,
        currentPos: BlockPos,
        facingPos: BlockPos
    ): BlockState {
        if (state.fluidState.isSource || facingState.fluidState.isSource) {
            level.scheduleTick(currentPos, state.fluidState.type, this.sourceFluid.getTickDelay(level))
        }

        return super.updateShape(state, facing, facingState, level, currentPos, facingPos)
    }

    override fun neighborChanged(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        block: Block,
        fromPos: BlockPos,
        isMoving: Boolean
    ) {
        if (!FluidInteractionRegistry.canInteract(level, pos)) {
            level.scheduleTick(pos, state.getFluidState().getType(), this.sourceFluid.getTickDelay(level))
        }
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block?, BlockState?>) {
        builder.add(this.levelProperty)
    }

    override fun pickupBlock(player: Player?, level: LevelAccessor, pos: BlockPos, state: BlockState): ItemStack {
        if (state.getValue(this.levelProperty) == 0) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11)
            return ItemStack(this.sourceFluid.bucket)
        } else {
            return ItemStack.EMPTY
        }
    }

    override fun getPickupSound() = this.sourceFluid.pickupSound

    companion object {
        private val STABLE_SHAPE: VoxelShape = box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0)
    }

    abstract class Fluid(private val source: Boolean, private val block: () -> CustomLevelLiquidBlock, properties: Properties) : BaseFlowingFluid(properties) {
        abstract val levelProperty: IntegerProperty
        abstract val maxLevel: Int

        init {
            if (!source) {
                registerDefaultState(stateDefinition.any().setValue(levelProperty, maxLevel - 1))
            }
        }

        override fun createLegacyBlock(state: FluidState): BlockState {
            val level = if (state.isSource) {
                0
            } else {
                val fallingOffset = if (state.getValue(FALLING)) {
                    maxLevel
                } else {
                    0
                }

                maxLevel - min(state.amount, maxLevel) + fallingOffset
            }

            return block().defaultBlockState().setValue(levelProperty, level)
        }

        override fun getFlowing(level: Int, falling: Boolean): FluidState =
            flowing.defaultFluidState().setValue(levelProperty, level.coerceAtMost(maxLevel)).setValue(FALLING, falling)

        override fun getAmount(state: FluidState): Int = if (state.isSource) {
            maxLevel
        } else {
            state.getValue(levelProperty)
        }

        override fun getOwnHeight(state: FluidState): Float {
            return if (state.isSource) {
                // Cause sharp-dropoff
                0.8888889f
            } else {
                super.getOwnHeight(state)
            }
        }

        override fun createFluidStateDefinition(builder: StateDefinition.Builder<net.minecraft.world.level.material.Fluid, FluidState>) {
            super.createFluidStateDefinition(builder)
            if (!source) {
                builder.add(levelProperty)
            }
        }

        override fun isSource(state: FluidState) = source
    }
}
