package net.msrandom.witchery.villages.block

import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.FenceGateBlock
import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.core.Direction
import net.minecraft.core.BlockPos
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockSetType
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape

class BlockStockade(
    val type: BlockSetType,
    private val _base: () -> Block,
    properties: Properties,
) : Block(properties) {
    val base
        get() = this._base()

    companion object {
        @JvmField
        val CONNECTIONS: IntegerProperty = IntegerProperty.create("connections", 0, 7)

        // Should probably auto gen these
        private val SHAPES = arrayOf(
            box(4.8, 0.0, 4.8, 11.2, 14.4, 11.2),
            box(0.8, 0.0, 4.8, 15.2, 14.4, 11.2),
            box(4.8, 0.0, 0.8, 11.2, 14.4, 15.2),
            box(0.8, 0.0, 0.8, 15.2, 14.4, 15.2),
            box(4.8, 0.0, 4.8, 11.2, 16.0, 11.2),
            box(0.8, 0.0, 4.8, 15.2, 16.0, 11.2),
            box(4.8, 0.0, 0.8, 11.2, 16.0, 15.2),
            box(0.8, 0.0, 0.8, 15.2, 16.0, 15.2)
        )
    }

    init {
        registerDefaultState(stateDefinition.any().setValue(CONNECTIONS, 0))
    }

    override fun stepOn(level: Level, pos: BlockPos, state: BlockState, entity: Entity) {
        if (!level.isClientSide && entity is LivingEntity) {
            // TODO Custom damage type
            entity.hurt(level.damageSources().cactus(), 3.0f)
        }
    }

    override fun updateShape(
        state: BlockState,
        direction: Direction,
        neighborState: BlockState,
        level: LevelAccessor,
        pos: BlockPos,
        neighborPos: BlockPos
    ) = setConnections(state, level, pos)

    override fun getStateForPlacement(context: BlockPlaceContext) =
        setConnections(defaultBlockState(), context.level, context.clickedPos)

    private fun setConnections(state: BlockState, world: BlockGetter, pos: BlockPos): BlockState {
        val flagX = canConnectTo(world, pos.east()) || canConnectTo(world, pos.west())
        val flagZ = canConnectTo(world, pos.north()) || canConnectTo(world, pos.south())

        val axis = when {
            flagX && flagZ -> Axis.ALL
            flagX -> Axis.X
            flagZ -> Axis.Z
            else -> Axis.NONE
        }

        val connections = if (canConnectTo(world, pos.above())) {
            axis.ordinal + 4
        } else {
            axis.ordinal
        }

        return state.setValue(CONNECTIONS, connections)
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block?, BlockState?>) {
        super.createBlockStateDefinition(builder)
        builder.add(CONNECTIONS)
    }

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape =
        SHAPES[state.getValue(CONNECTIONS)]

    private fun canConnectTo(world: BlockGetter, pos: BlockPos) =
        world.getBlockState(pos).let {
            it.block is FenceGateBlock || it.block is BlockStockade
        }

    private enum class Axis {
        NONE,
        X,
        Z,
        ALL,
    }
}
