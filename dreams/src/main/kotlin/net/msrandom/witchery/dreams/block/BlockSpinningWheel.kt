package net.msrandom.witchery.dreams.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.Containers
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.HorizontalDirectionalBlock
import net.minecraft.world.level.block.Mirror
import net.minecraft.world.level.block.Rotation
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.DirectionProperty
import net.minecraft.world.phys.BlockHitResult
import net.msrandom.witchery.dreams.block.entity.DreamBlockEntities
import java.util.function.Function

class BlockSpinningWheel(properties: Properties) : BaseEntityBlock(properties) {
    override fun codec(): MapCodec<BlockSpinningWheel> = simpleCodec(::BlockSpinningWheel)

    override fun getStateForPlacement(context: BlockPlaceContext): BlockState =
        defaultBlockState().setValue(FACING, context.horizontalDirection)

    public override fun rotate(state: BlockState, rot: Rotation): BlockState =
        state.setValue(FACING, rot.rotate(state.getValue(FACING)))

    public override fun mirror(state: BlockState, mirrorIn: Mirror): BlockState =
        state.rotate(mirrorIn.getRotation(state.getValue(FACING)))

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(FACING)
    }

    override fun useWithoutItem(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hitResult: BlockHitResult
    ): InteractionResult {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS
        } else {
            DreamBlockEntities.spinningWheel.getBlockEntity(level, pos)?.let(player::openMenu)

            return InteractionResult.CONSUME
        }
    }

    override fun onRemove(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        newState: BlockState,
        movedByPiston: Boolean,
    ) {
        val entity = DreamBlockEntities.spinningWheel.getBlockEntity(level, pos)

        if (entity != null) {
            Containers.dropContents(level, pos, entity)
            level.updateNeighbourForOutputSignal(pos, this)
        }

        super.onRemove(state, level, pos, newState, movedByPiston)
    }

    override fun hasAnalogOutputSignal(state: BlockState) = true

    override fun getAnalogOutputSignal(state: BlockState, world: Level, pos: BlockPos) =
        AbstractContainerMenu.getRedstoneSignalFromContainer(DreamBlockEntities.spinningWheel.getBlockEntity(world, pos))

    override fun newBlockEntity(pos: BlockPos, state: BlockState) =
        DreamBlockEntities.spinningWheel.create(pos, state)

    override fun <T : BlockEntity> getTicker(
        level: Level,
        state: BlockState,
        blockEntityType: BlockEntityType<T>,
    ) = createTickerHelper(
        blockEntityType,
        DreamBlockEntities.spinningWheel,
    ) { _, _, _, blockEntity -> blockEntity.update() }

    companion object {
        val FACING: DirectionProperty = HorizontalDirectionalBlock.FACING
    }
}
