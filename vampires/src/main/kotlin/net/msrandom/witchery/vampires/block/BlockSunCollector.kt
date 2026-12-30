package net.msrandom.witchery.vampires.block

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.InteractionHand
import net.minecraft.world.ItemInteractionResult
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.DaylightDetectorBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.block.state.StateDefinition
import net.minecraft.world.level.block.state.properties.IntegerProperty
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.init.items.WitcheryIngredientItems
import net.msrandom.witchery.vampires.item.VampireItems

class BlockSunCollector(properties: Properties) : Block(properties) {
    init {
        registerDefaultState(stateDefinition.any().setValue(POWER, 0))
    }

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape = AABB

    override fun neighborChanged(
        state: BlockState,
        level: Level,
        pos: BlockPos,
        neighborBlock: Block,
        neighborPos: BlockPos,
        movedByPiston: Boolean
    ) {
        if (level.isClientSide) {
            return
        }

        val powerLevel = state.getValue(POWER)

        if (powerLevel !in 1 until 15) {
            return
        }

        for (direction in Direction.Plane.HORIZONTAL) {
            val other = pos.relative(direction)
            val otherState = level.getBlockState(other)
            val otherBlock = otherState.block

            if (otherBlock !is DaylightDetectorBlock) {
                continue
            }

            val power = otherState.getSignal(level, other, direction)

            if (power == powerLevel + 1) {
                level.setBlock(pos, state.setValue(POWER, powerLevel + 1), UPDATE_ALL)
                break
            }

            break
        }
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
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS
        }

        val power = state.getValue(POWER)
        if (power == 0) {
            val stack = player.getItemInHand(hand)
            if (stack.item === WitcheryIngredientItems.QUARTZ_SPHERE) {
                stack.shrink(1)
                level.setBlock(pos, state.setValue(POWER, 1), UPDATE_ALL)
            }
        } else if (power < 15) {
            player.spawnAtLocation(ItemStack(WitcheryIngredientItems.QUARTZ_SPHERE))
            level.setBlock(pos, state.setValue(POWER, 0), UPDATE_ALL)
        } else {
            player.spawnAtLocation(VampireItems.sunGrenade.defaultInstance)
            level.setBlock(pos, state.setValue(POWER, 0), UPDATE_ALL)
        }

        return ItemInteractionResult.CONSUME
    }

    override fun createBlockStateDefinition(builder: StateDefinition.Builder<Block?, BlockState?>) {
        super.createBlockStateDefinition(builder)
        builder.add(POWER)
    }

    companion object {
        private val POWER = IntegerProperty.create("power", 0, 15)
        private val AABB = Shapes.box(0.2, 0.0, 0.2, 0.8, 0.8, 0.8)
    }
}
