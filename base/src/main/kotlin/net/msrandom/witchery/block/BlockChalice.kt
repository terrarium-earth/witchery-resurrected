package net.msrandom.witchery.block

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.DustParticleOptions
import net.minecraft.util.RandomSource
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.SupportType
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.VoxelShape

class BlockChalice(val isFull: Boolean, properties: Properties) : Block(properties) {
    override fun getShape(state: BlockState, source: BlockGetter, pos: BlockPos, collisionContext: CollisionContext): VoxelShape = AABB

    override fun canSurvive(state: BlockState, level: LevelReader, pos: BlockPos): Boolean {
        val pos = pos.below()
        val state = level.getBlockState(pos)

        return state.isFaceSturdy(level, pos, Direction.UP, SupportType.CENTER) && state.isSolid
    }

    override fun animateTick(state: BlockState, world: Level, pos: BlockPos, random: RandomSource) {
        if (isFull) {
            val particleX = (pos.x + 0.5f).toDouble()
            val particleY = (pos.y + 0.7f).toDouble()
            val particleZ = (pos.z + 0.5f).toDouble()
            world.addParticle(DustParticleOptions.REDSTONE, particleX, particleY, particleZ, 0.0, 0.0, 0.0)
        }
    }

    companion object {
        private val AABB = box(5.5, 0.0, 5.5, 10.5, 11.0, 10.5)
    }
}
