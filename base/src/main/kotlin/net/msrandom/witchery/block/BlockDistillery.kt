package net.msrandom.witchery.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.util.RandomSource
import net.minecraft.world.Containers
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.BlockPlaceContext
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.*
import net.minecraft.world.level.block.entity.BlockEntity
import net.minecraft.world.level.block.entity.BlockEntityTicker
import net.minecraft.world.level.block.entity.BlockEntityType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.phys.BlockHitResult
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryTileEntities

class BlockDistillery(properties: Properties) : BaseEntityBlock(properties) {
    init {
        registerDefaultState(stateDefinition.any().setValue(LIT, false).setValue(FACING, Direction.NORTH))
    }

    override fun codec(): MapCodec<BlockDistillery> = simpleCodec(::BlockDistillery)

    override fun useItemOn(
        stack: ItemStack,
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hand: InteractionHand,
        hitResult: BlockHitResult,
    ): ItemInteractionResult {
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS
        }

        val entity = WitcheryTileEntities.DISTILLERY.getBlockEntity(level, pos)
        if (entity != null) {
            player.openMenu(entity)
        }

        return ItemInteractionResult.CONSUME
    }

    override fun animateTick(state: BlockState, level: Level, pos: BlockPos, random: RandomSource) {
        if (state.getValue(LIT)) {
            val particleX = (pos.x + 0.4f + random.nextFloat() * 0.2f).toDouble()
            val particleY = (pos.y + 1.0f + random.nextFloat() * 0.3f).toDouble()
            val particleZ = (pos.z + 0.4f + random.nextFloat() * 0.2f).toDouble()
            level.addParticle(ParticleTypes.INSTANT_EFFECT, particleX, particleY, particleZ, 0.0, 0.0, 0.0)
        }
    }

    override fun getStateForPlacement(blockPlaceContext: BlockPlaceContext): BlockState {
        return defaultBlockState().setValue(FACING, blockPlaceContext.horizontalDirection.opposite)
    }

    override fun rotate(state: BlockState, rot: Rotation): BlockState {
        return state.setValue(FACING, rot.rotate(state.getValue(FACING)))
    }

    override fun mirror(state: BlockState, mirror: Mirror): BlockState {
        return state.rotate(mirror.getRotation(state.getValue(FACING)))
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block, BlockState>) {
        super.createBlockStateDefinition(builder)
        builder.add(LIT, FACING)
    }

    @Suppress("DEPRECATION")
    override fun onRemove(state: BlockState, level: Level, pos: BlockPos, newState: BlockState, movedByPiston: Boolean) {
        if (state.`is`(newState.block)) {
            return
        }

        val entity = WitcheryTileEntities.DISTILLERY.getBlockEntity(level, pos)
        if (entity != null) {
            Containers.dropContents(level, pos, entity)
            level.updateNeighbourForOutputSignal(pos, this)
        }
        super.onRemove(state, level, pos, newState, movedByPiston)
    }

    override fun hasAnalogOutputSignal(state: BlockState): Boolean {
        return true
    }

    override fun getAnalogOutputSignal(state: BlockState, world: Level, pos: BlockPos): Int {
        return AbstractContainerMenu.getRedstoneSignalFromContainer(WitcheryTileEntities.DISTILLERY.getBlockEntity(world, pos))
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState) = WitcheryTileEntities.DISTILLERY.create(pos, state)

    override fun <T : BlockEntity> getTicker(
        level: Level,
        state: BlockState,
        blockEntityType: BlockEntityType<T?>
    ): BlockEntityTicker<T?>? {
        if (level.isClientSide) {
            return null
        }

        return createTickerHelper(blockEntityType, WitcheryTileEntities.DISTILLERY) { level, pos, state, blockEntity ->
            blockEntity.serverTick()
        }
    }

    override fun getRenderShape(state: BlockState) = RenderShape.MODEL

    companion object {
        private val FACING = HorizontalDirectionalBlock.FACING
        private val LIT = BlockStateProperties.LIT

        fun updateDistilleryBlockState(burning: Boolean, world: Level, pos: BlockPos) {
            world.setBlockAndUpdate(pos, WitcheryBlocks.DISTILLERY.defaultBlockState().setValue(FACING, world.getBlockState(pos).getValue(FACING)).setValue(LIT, burning))
        }
    }
}
