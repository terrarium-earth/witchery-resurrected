package net.msrandom.witchery.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.BaseEntityBlock
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.level.levelgen.structure.BoundingBox
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.EntityCollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.init.WitcheryTileEntities

class BlockBarrier(properties: Properties) : BaseEntityBlock(properties) {
    override fun codec(): MapCodec<BlockBarrier> = simpleCodec(::BlockBarrier)

    override fun getShape(state: BlockState, level: BlockGetter, pos: BlockPos, context: CollisionContext): VoxelShape =
        Shapes.empty()

    override fun getCollisionShape(state: BlockState, blockGetter: BlockGetter, pos: BlockPos, collisionContext: CollisionContext): VoxelShape {
        val barrier = WitcheryTileEntities.BARRIER.getBlockEntity(blockGetter, pos)

        if (barrier != null && collisionContext is EntityCollisionContext) {
            val entity = collisionContext.entity

            if (entity is Player && (!barrier.blocksPlayers || entity.abilities.instabuild && entity.isShiftKeyDown || barrier.isOwner(entity))) {
                return Shapes.empty()
            }
        }

        return Shapes.block()
    }

    override fun tick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState())
    }

    @Suppress("DEPRECATION")
    override fun skipRendering(state: BlockState, neighborState: BlockState, direction: Direction) =
        neighborState.`is`(this) || super.skipRendering(state, neighborState, direction)

    override fun newBlockEntity(pos: BlockPos, state: BlockState) = WitcheryTileEntities.BARRIER.create(pos, state)

    companion object {
        @JvmStatic
        fun setBlock(world: Level, pos: BlockPos, ticksUntilExpiration: Int, blocksPlayers: Boolean, owner: Player?) {
            setBlock(world, pos, ticksUntilExpiration, blocksPlayers, owner, false)
        }

        @JvmStatic
        fun setBlock(level: Level, pos: BlockPos, ticksUntilExpiration: Int, blocksPlayers: Boolean, owner: Player?, skipCreate: Boolean) {
            if (!skipCreate) {
                level.setBlock(pos, WitcheryBlocks.barrier.defaultBlockState(), 3)
            }

            val ticks = (level as ServerLevel).blockTicks
            ticks.clearArea(BoundingBox(pos))
            level.scheduleTick(pos, WitcheryBlocks.barrier, ticksUntilExpiration)

            val entity = WitcheryTileEntities.BARRIER.getBlockEntity(level, pos)

            if (entity != null) {
                entity.blocksPlayers = blocksPlayers
                entity.setOwner(owner)
            }
        }
    }
}
