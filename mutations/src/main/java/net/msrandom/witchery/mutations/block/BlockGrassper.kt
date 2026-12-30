package net.msrandom.witchery.mutations.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.*
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelAccessor
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.level.block.state.properties.BooleanProperty
import net.minecraft.world.level.block.state.properties.DirectionProperty
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.mutations.block.entity.MutationTileEntities.grassper
import net.msrandom.witchery.mutations.block.entity.TileEntityGrassper
import java.util.function.Function

class BlockGrassper(properties: Properties) : BaseEntityBlock(properties) {
    init {
        this.registerDefaultState(
            getStateDefinition()
                .any()
                .setValue(FACING, Direction.NORTH)
                .setValue(OPEN, false)
        )
    }

    override fun codec(): MapCodec<BlockGrassper> = simpleCodec(::BlockGrassper)

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext) =
        AABB

    override fun getRenderShape(state: BlockState) = RenderShape.MODEL

    override fun useWithoutItem(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hitResult: BlockHitResult
    ): InteractionResult {
        val tileEntity = level.getBlockEntity(pos) as? TileEntityGrassper ?: return super.useWithoutItem(
            state,
            level,
            pos,
            player,
            hitResult,
        )

        val grassperItem = tileEntity.getItem(0)

        if (grassperItem.isEmpty) {
            return super.useWithoutItem(state, level, pos, player, hitResult)
        }

        tileEntity.setItem(0, ItemStack.EMPTY)
        level.setBlock(pos, state.setValue(OPEN, false), UPDATE_CLIENTS)

        if (!level.isClientSide) {
            level.addFreshEntity(
                ItemEntity(
                    level,
                    pos.x + 0.5,
                    pos.y + 0.8,
                    pos.z + 0.5,
                    grassperItem,
                )
            )
        }

        return InteractionResult.sidedSuccess(level.isClientSide())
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
        val tileEntity = level.getBlockEntity(pos) as TileEntityGrassper?

        if (tileEntity != null) {
            val grassperItem = tileEntity.getItem(0)

            if (!grassperItem.isEmpty) {
                return super.useItemOn(stack, state, level, pos, player, hand, hitResult)
            } else if (!stack.isEmpty) {
                tileEntity.setItem(0, stack.split(1))
                level.setBlock(pos, state.setValue(OPEN, true), UPDATE_CLIENTS)
            }
        }

        return ItemInteractionResult.sidedSuccess(level.isClientSide())
    }

    public override fun rotate(state: BlockState, rot: Rotation): BlockState =
        state.setValue(FACING, rot.rotate(state.getValue(FACING)))

    public override fun mirror(state: BlockState, mirror: Mirror): BlockState =
        state.rotate(mirror.getRotation(state.getValue(FACING)))

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block?, BlockState?>) {
        super.createBlockStateDefinition(builder)
        builder.add(OPEN, FACING)
    }

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState =
        defaultBlockState().setValue(FACING, context.horizontalDirection.opposite)

    override fun onRemove(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        newState: BlockState,
        movedByPiston: Boolean
    ) {
        if (newState.`is`(this)) {
            return
        }

        val entity = grassper.getBlockEntity(level, pos)
        if (entity != null) {
            Containers.dropContents(level, pos, entity)
            level.updateNeighbourForOutputSignal(pos, this)
        }
        super.onRemove(state, level, pos, newState, movedByPiston)
    }

    public override fun hasAnalogOutputSignal(state: BlockState): Boolean {
        return true
    }

    public override fun getAnalogOutputSignal(state: BlockState, world: Level, pos: BlockPos): Int {
        return AbstractContainerMenu.getRedstoneSignalFromContainer(world.getBlockEntity(pos) as Container?)
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState): BlockEntity? {
        return grassper.create(pos, state)
    }

    override fun updateShape(
        state: BlockState,
        direction: Direction,
        neighborState: BlockState,
        level: LevelAccessor,
        pos: BlockPos,
        neighborPos: BlockPos
    ): BlockState {
        val grassper = grassper.getBlockEntity(level, pos)

        val open = grassper != null && !grassper.getItem(0).isEmpty

        return state.setValue(OPEN, open)
    }

    companion object {
        val FACING: DirectionProperty = HorizontalDirectionalBlock.FACING
        val OPEN: BooleanProperty = BlockStateProperties.OPEN
        private val AABB: VoxelShape = Shapes.box(0.0, 0.0, 0.0, 1.0, 0.51, 1.0)
    }
}
