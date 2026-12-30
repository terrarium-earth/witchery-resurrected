package net.msrandom.witchery.block

import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.util.RandomSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState
import net.msrandom.witchery.util.TeleportationUtil
import net.msrandom.witchery.util.isAir

class BlockEnderBramble(properties: Properties) : BlockBramble(properties) {
    override fun animateTick(state: BlockState, world: Level, pos: BlockPos, random: RandomSource) {
        if (random.nextBoolean()) {
            val particleX = pos.x + random.nextFloat().toDouble()
            val particleY = pos.y + 0.15f + random.nextFloat() * 0.3f + 0.5
            val particleZ = pos.z + random.nextFloat().toDouble()
            world.addParticle(ParticleTypes.PORTAL, particleX, particleY, particleZ, 0.0, -1.2, 0.0)
        }
    }

    override fun entityInside(state: BlockState, world: Level, pos: BlockPos, entity: Entity) {
        if (!world.isClientSide) {
            if (entity is LivingEntity) {
                val distance = 500
                val doubleDistance = 1000
                var p = pos.offset(world.random.nextInt(doubleDistance) - distance, 0, world.random.nextInt(doubleDistance) - distance)
                val maxY = (p.y + 64).coerceAtMost(250)
                while (!world.getBlockState(p).isSolid && p.y >= 0) {
                    p = p.below()
                }
                while ((!world.getBlockState(p).isSolid || world.getBlockState(p).block === Blocks.BEDROCK || !world.isAir(p.above()) || !world.isAir(p.above(2)) || !world.isAir(p.above(3))) && p.y < maxY) {
                    p = p.above()
                }
                if (p.y in 1 until maxY) {
                    TeleportationUtil.teleport(p, world.dimension(), entity)
                }
            }
        }
    }
}
