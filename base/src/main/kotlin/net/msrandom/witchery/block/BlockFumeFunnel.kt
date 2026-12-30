package net.msrandom.witchery.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.util.RandomSource
import net.minecraft.util.StringRepresentable
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.Mirror
import net.minecraft.world.level.block.Rotation
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.EnumProperty
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.block.entity.TileEntityWitchesOven
import net.msrandom.witchery.init.WitcheryBlocks
import java.util.*

class BlockFumeFunnel(properties: Properties) : HorizontalDirectionalBlock(properties) {
    init {
        registerDefaultState(this.getStateDefinition().any().setValue(FACING, Direction.NORTH).setValue(CONNECTIONS, Connections.NONE).setValue(LIT, false))
    }

    override fun codec(): MapCodec<BlockFumeFunnel> = simpleCodec(::BlockFumeFunnel)

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape {
        if (state.getValue(CONNECTIONS) == Connections.TOP) {
            return CHIMNEY_SHAPES.getValue(state.getValue(FACING))
        }

        return DEFAULT_SHAPE
    }

    override fun useItemOn(
        stack: ItemStack,
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hand: InteractionHand,
        hitResult: BlockHitResult
    ): ItemInteractionResult {
        var pos = pos

        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS
        }

        when (state.getValue(FACING).axis) {
            Direction.Axis.Z -> if (level.getBlockState(pos.east()).`is`(WitcheryBlocks.WITCHES_OVEN)) {
                pos = pos.east()
            } else if (level.getBlockState(pos.west()).`is`(WitcheryBlocks.WITCHES_OVEN)) {
                pos = pos.west()
            } else if (level.getBlockState(pos.below()).`is`(WitcheryBlocks.WITCHES_OVEN)) {
                pos = pos.below()
            }

            Direction.Axis.X -> if (level.getBlockState(pos.south()).`is`(WitcheryBlocks.WITCHES_OVEN)) {
                pos = pos.south()
            } else if (level.getBlockState(pos.north()).`is`(WitcheryBlocks.WITCHES_OVEN)) {
                pos = pos.north()
            } else if (level.getBlockState(pos.below()).`is`(WitcheryBlocks.WITCHES_OVEN)) {
                pos = pos.below()
            }

            else -> {}
        }

        val te = level.getBlockEntity(pos)
        if (te is TileEntityWitchesOven) {
            player.openMenu(te)
        }
        return ItemInteractionResult.CONSUME
    }

    override fun getStateForPlacement(blockPlaceContext: BlockPlaceContext) = getShape(
        defaultBlockState().setValue(FACING, blockPlaceContext.horizontalDirection.opposite),
        blockPlaceContext.clickedPos,
        blockPlaceContext.level,
    )

    override fun rotate(state: BlockState, rotation: Rotation): BlockState {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)))
    }

    override fun mirror(state: BlockState, mirror: Mirror): BlockState {
        return state.rotate(mirror.getRotation(state.getValue(FACING)))
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(FACING, CONNECTIONS, LIT)
    }

    override fun animateTick(state: BlockState, world: Level, pos: BlockPos, random: RandomSource) {
        if (state.getValue<Boolean>(LIT)) {
            val particleX = (pos.x + 0.45f).toDouble()
            val particleY = (pos.y + 0.4f).toDouble()
            val particleZ = (pos.z + 0.5f).toDouble()
            world.addParticle(ParticleTypes.SMOKE, particleX, particleY, particleZ, 0.0, 0.0, 0.0)
        }
    }

    @Suppress("DEPRECATION")
    override fun updateShape(state: BlockState, direction: Direction, neighborState: BlockState, levelAccessor: LevelAccessor, pos: BlockPos, neighborPos: BlockPos) =
        getShape(
            super.updateShape(state, direction, neighborState, levelAccessor, pos, neighborPos),
            pos,
            levelAccessor,
        )

    private fun getShape(state: BlockState, pos: BlockPos, level: LevelAccessor): BlockState {
        var state = state
        val facing: Direction = state.getValue(FACING)

        val ovenDirection = when (facing) {
            Direction.NORTH -> Direction.WEST
            Direction.SOUTH -> Direction.EAST
            Direction.WEST -> Direction.SOUTH
            Direction.EAST -> Direction.NORTH
            else -> throw UnsupportedOperationException()
        }

        val left = level.getBlockState(pos.relative(ovenDirection))
        val right = level.getBlockState(pos.relative(ovenDirection.opposite))
        val below = level.getBlockState(pos.below())

        fun isLitOven(state: BlockState) =
            state.`is`(WitcheryBlocks.WITCHES_OVEN) && state.getValue(BlockStateProperties.LIT)

        state = state.setValue(LIT, isLitOven(left) || isLitOven(right) || isLitOven(below) && below.getValue(FACING) == facing)

        return if (below.block is BlockWitchesOven && below.getValue(FACING) == facing) {
            state.setValue(CONNECTIONS, Connections.TOP)
        } else if (left.block is BlockWitchesOven && left.getValue(FACING) == facing) {
            if (right.block is BlockWitchesOven && right.getValue(FACING) == facing) {
                state.setValue(CONNECTIONS, Connections.SIDES)
            } else {
                state.setValue(CONNECTIONS, Connections.LEFT)
            }
        } else if (right.block is BlockWitchesOven && right.getValue(FACING) == facing) {
            state.setValue(CONNECTIONS, Connections.RIGHT)
        } else {
            state.setValue(CONNECTIONS, Connections.NONE)
        }
    }

    enum class Connections : StringRepresentable {
        NONE,
        RIGHT,
        LEFT,
        SIDES,
        TOP;

        override fun getSerializedName() = name.lowercase()
    }

    companion object {
        val CONNECTIONS: EnumProperty<Connections> = EnumProperty.create("connections", Connections::class.java)
        val LIT: BooleanProperty = BlockStateProperties.LIT

        private val DEFAULT_SHAPE = box(2.0, 0.0, 2.0, 14.0, 13.0, 14.0)

        private val CHIMNEY_SHAPES = EnumMap<Direction, VoxelShape>(Direction::class.java).also {
            it[Direction.NORTH] = box(5.5, 0.0, 12.0, 10.5, 14.0, 16.0)
            it[Direction.SOUTH] = box(5.5, 0.0, 0.0, 10.5, 14.0, 4.0)

            it[Direction.WEST] = box(12.0, 0.0, 5.5, 16.0, 14.0, 10.5)
            it[Direction.EAST] = box(0.0, 0.0, 5.5, 4.0, 14.0, 10.5)
        }
    }
}
