package net.msrandom.witchery.symbology.block

import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.util.RandomSource
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.RenderShape
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.shapes.CollisionContext
import net.minecraft.world.phys.shapes.Shapes
import net.minecraft.world.phys.shapes.VoxelShape

// TODO (release) Custom chunk render type to allow bloom
class LumosBlock(properties: Properties) : Block(properties) {
    override fun getRenderShape(state: BlockState) = RenderShape.INVISIBLE

    override fun getShape(
        state: BlockState,
        level: BlockGetter,
        pos: BlockPos,
        context: CollisionContext
    ): VoxelShape = AABB

    override fun animateTick(state: BlockState, world: Level, pos: BlockPos, random: RandomSource) {
        if (random.nextInt(3) == 0) {
            return
        }

        val x = pos.x + random.nextInt(3) * 0.05 + 0.45
        val y = pos.y + random.nextInt(4) * 0.1 + 0.4
        val z = pos.z + random.nextInt(3) * 0.05 + 0.45
        world.addParticle(ParticleTypes.FLAME, x, y, z, 0.0, 0.0, 0.0)
    }

    companion object {
        private val AABB = Shapes.box(0.4, 0.4, 0.4, 0.6, 0.6, 0.6)
    }
}
