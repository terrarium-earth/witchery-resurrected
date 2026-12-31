package net.msrandom.witchery.brewing.block

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.util.allowedToSet
import net.msrandom.witchery.util.isBlockBreakable

class TemporaryHoldBlock(private val block: BlockState, properties: Properties) : Block(properties) {
    override fun getRenderShape(state: BlockState) = RenderShape.INVISIBLE
    override fun skipRendering(state: BlockState, adjacentState: BlockState, direction: Direction) = true

    override fun tick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
        super.tick(state, level, pos, random)

        level.setBlock(pos, block, UPDATE_ALL)
    }

    fun hold(world: Level, pos: BlockPos, timeoutTicks: Int, actor: Entity?, playerThrown: Boolean) {
        if (world.isClientSide) {
            return
        }

        val state = world.getBlockState(pos)

        if (!world.allowedToSet(actor, playerThrown, pos) || !world.isBlockBreakable(actor, playerThrown, pos, state)) {
            return
        }

        world.scheduleTick(pos, this, timeoutTicks)
    }
}
