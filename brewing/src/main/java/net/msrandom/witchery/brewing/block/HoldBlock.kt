package net.msrandom.witchery.brewing.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.brewing.block.BrewingBlocks.temporaryHold
import net.msrandom.witchery.brewing.block.entity.BrewingTileEntities.hold
import net.msrandom.witchery.util.allowedToSet
import net.msrandom.witchery.util.isBlockBreakable

class HoldBlock(properties: Properties) : BaseEntityBlock(properties) {
    override fun codec(): MapCodec<HoldBlock> = simpleCodec(::HoldBlock)

    override fun getRenderShape(state: BlockState) = RenderShape.INVISIBLE
    override fun skipRendering(state: BlockState, adjacentState: BlockState, direction: Direction) = true

    override fun tick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
        super.tick(state, level, pos, random)
        val entity = hold.getBlockEntity(level, pos) ?: return

        val held = entity.heldBlock()

        if (held == null) {
            level.removeBlock(pos, false)
        } else {
            level.setBlock(pos, held, UPDATE_ALL)
        }
    }

    fun hold(world: Level, pos: BlockPos, timeoutTicks: Int, actor: Entity?, playerThrown: Boolean) {
        if (world.isClientSide) {
            return
        }

        val state = world.getBlockState(pos)

        if (!world.allowedToSet(actor, playerThrown, pos) || !world.isBlockBreakable(actor, playerThrown, pos, state)) {
            return
        }

        val entity = hold.getBlockEntity(world, pos)
        world.setBlock(pos, temporaryHold.defaultBlockState(), UPDATE_ALL)
        entity?.saveBlock(timeoutTicks, state)
    }

    override fun newBlockEntity(pos: BlockPos, state: BlockState) = hold.create(pos, state)
}
