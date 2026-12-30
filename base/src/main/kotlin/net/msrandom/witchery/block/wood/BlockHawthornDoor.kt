package net.msrandom.witchery.block.wood

import net.minecraft.core.BlockPos
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.DoorBlock
import net.minecraft.world.level.block.EntityBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.properties.BlockSetType
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf
import net.minecraft.world.level.pathfinder.PathType
import net.minecraft.world.phys.BlockHitResult
import net.msrandom.witchery.block.handleItem
import net.msrandom.witchery.entity.ai.HawthornDoorSuperstition
import net.msrandom.witchery.init.WitcheryTileEntities

class BlockHawthornDoor(blockSetType: BlockSetType, properties: Properties) : DoorBlock(blockSetType, properties), EntityBlock {
    override fun getBlockPathType(state: BlockState, level: BlockGetter, pos: BlockPos, mob: Mob?): PathType? {
        if (HawthornDoorSuperstition.isAvoidingPos(mob, pos.x, pos.y, pos.z)) {
            return PathType.DOOR_IRON_CLOSED
        }

        return null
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
        val lowerPos = if (state.getValue(HALF) == DoubleBlockHalf.LOWER) pos else pos.below()
        val lowerState = if (pos == lowerPos) state else level.getBlockState(lowerPos)

        if (lowerState.block !== this) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION
        }

        return if (handleItem(level, lowerPos, player, hand)) {
            ItemInteractionResult.sidedSuccess(level.isClientSide)
        } else {
            super.useItemOn(stack, state, level, pos, player, hand, hitResult)
        }
    }

    override fun triggerEvent(state: BlockState, world: Level, pos: BlockPos, id: Int, param: Int) =
        world.getBlockEntity(pos)?.triggerEvent(id, param) == true

    override fun newBlockEntity(pos: BlockPos, state: BlockState) = WitcheryTileEntities.bloodTrap.create(pos, state)
}
