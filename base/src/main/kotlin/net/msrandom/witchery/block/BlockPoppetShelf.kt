package net.msrandom.witchery.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.world.Containers
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.msrandom.witchery.init.WitcheryTileEntities

class BlockPoppetShelf(properties: Properties) : BaseEntityBlock(properties) {
    override fun codec(): MapCodec<BlockPoppetShelf> = simpleCodec(::BlockPoppetShelf)

    override fun getShape(state: BlockState, source: BlockGetter, pos: BlockPos, collisionContext: CollisionContext) = AABB

    override fun useItemOn(
        stack: ItemStack,
        state: BlockState,
        level: Level,
        pos: BlockPos,
        player: Player,
        hand: InteractionHand,
        hitResult: BlockHitResult
    ): ItemInteractionResult {
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS
        }

        val tileEntity = WitcheryTileEntities.POPPET_SHELF.getBlockEntity(level, pos)
        if (tileEntity != null) {
            player.openMenu(tileEntity)
        }

        return ItemInteractionResult.CONSUME
    }

    @Suppress("DEPRECATION")
    override fun onRemove(state: BlockState, level: Level, pos: BlockPos, newState: BlockState, movedByPiston: Boolean) {
        val tileEntity = WitcheryTileEntities.POPPET_SHELF.getBlockEntity(level, pos)
        if (tileEntity != null) {
            Containers.dropContents(level, pos, tileEntity)
            level.updateNeighbourForOutputSignal(pos, this)
        }
        super.onRemove(state, level, pos, newState, movedByPiston)
    }

    override fun hasAnalogOutputSignal(state: BlockState) = true

    override fun getAnalogOutputSignal(state: BlockState, world: Level, pos: BlockPos): Int {
        return AbstractContainerMenu.getRedstoneSignalFromContainer(WitcheryTileEntities.POPPET_SHELF.getBlockEntity(world, pos))
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState) = WitcheryTileEntities.POPPET_SHELF.create(pos, state)

    override fun getRenderShape(state: BlockState?) = RenderShape.MODEL

    companion object {
        private val AABB = box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0)
    }
}
