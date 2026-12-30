package net.msrandom.witchery.block

import com.mojang.serialization.MapCodec
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.BlockTags
import net.minecraft.util.RandomSource
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.LevelReader
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.BushBlock
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape
import net.msrandom.witchery.util.spreadPlant

class BlockGlintWeed(properties: Properties) : BushBlock(properties) {
    override fun codec(): MapCodec<BlockGlintWeed> = simpleCodec(::BlockGlintWeed)

    override fun getShape(state: BlockState, source: BlockGetter, pos: BlockPos, collisionContext: CollisionContext): VoxelShape = AABB

    override fun randomTick(state: BlockState, level: ServerLevel, pos: BlockPos, random: RandomSource) {
        if (level.random.nextInt(6) != 0) {
            return
        }

        spreadPlant(level, this, pos, random) {
            val state = level.getBlockState(it.below())

            state.canSurvive(level, it.below()) && (state.`is`(BlockTags.DIRT) || state.`is`(BlockTags.SAND) || state.`is`(Blocks.FARMLAND))
        }
    }

    override fun animateTick(state: BlockState, world: Level, pos: BlockPos, random: RandomSource) {
        val particleX = (pos.x + 0.4f + random.nextInt(3) * 0.1f).toDouble()
        val particleY = (pos.y + 0.4f + random.nextInt(3) * 0.1f).toDouble()
        val particleZ = (pos.z + 0.4f + random.nextInt(3) * 0.1f).toDouble()
        world.addParticle(ParticleTypes.FLAME, particleX, particleY, particleZ, 0.0, 0.0, 0.0)
    }

    override fun canSurvive(state: BlockState, levelReader: LevelReader, pos: BlockPos): Boolean {
        val stateBelow = levelReader.getBlockState(pos.below())
        val stateAbove = levelReader.getBlockState(pos.above())
        return super.canSurvive(state, levelReader, pos) && (stateBelow.isSolid || stateAbove.isSolid)
    }

    override fun mayPlaceOn(state: BlockState, blockGetter: BlockGetter, pos: BlockPos): Boolean {
        return state.isSolidRender(blockGetter, pos)
    }

    companion object {
        private val AABB = Shapes.box(0.05, 0.0, 0.05, 0.95, 1.0, 0.95)
    }
}
