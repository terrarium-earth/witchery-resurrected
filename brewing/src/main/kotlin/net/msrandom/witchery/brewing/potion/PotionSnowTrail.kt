package net.msrandom.witchery.brewing.potion

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.util.Mth
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.animal.SnowGolem
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.util.CircleUtils.filled
import net.msrandom.witchery.util.isBlockBreakable
import net.msrandom.witchery.util.isAir

class PotionSnowTrail : WitcheryPotion(0xD816E), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override fun affectBlock(
        source: Entity?,
        thrower: Entity?,
        playerThrown: Boolean,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        radius: Int,
        amplifier: Int,
        effectScale: Double,
        strengthModifier: Int
    ) = createSnowCovering(world, position, amplifier * 2 + 2, permissionEntity, playerThrown)

    override fun shouldApplyEffectTickThisTick(duration: Int, amplifier: Int) = duration % 10 == 0

    override fun applyEffectTick(entity: LivingEntity, amplifier: Int): Boolean {
        if (entity.level().isClientSide) {
            return true
        }

        for (z in 0..1) {
            for (x in 0..1) {
                val x = Mth.floor(entity.x + (x - 0.5) * 0.5)
                val y = entity.blockY
                val z = Mth.floor(entity.z + (z - 0.5) * 0.5)

                val pos = BlockPos(x, y, z)

                if (entity.level().isAir(pos)) {
                    val temp = entity.level().getBiome(pos).value().getTemperature(pos)
                    if (temp < 1.6f && Blocks.SNOW.defaultBlockState().canSurvive(entity.level(), pos)) {
                        entity.level().setBlock(pos, Blocks.SNOW.defaultBlockState(), Block.UPDATE_ALL)
                    }
                }
            }
        }

        if (entity is SnowGolem && entity.level().random.nextInt(20) == 0) {
            entity.level().explode(entity, entity.x, entity.y, entity.z, 3.0f, Level.ExplosionInteraction.NONE)
            createSnowCovering(entity.level(), entity.blockPosition(), 8, entity, true)
            entity.remove(Entity.RemovalReason.KILLED)
        }

        return true
    }

    companion object {
        private fun setBlockToSnow(world: Level, pos: BlockPos) {
            if (Blocks.SNOW.defaultBlockState().canSurvive(world, pos)) {
                world.setBlock(pos, Blocks.SNOW.defaultBlockState(), Block.UPDATE_ALL)
            }
        }

        fun createSnowCovering(world: Level, pos: BlockPos, radius: Int, source: Entity?, playerThrown: Boolean) {
            if (!world.isBlockBreakable(source, playerThrown, pos)) {
                return
            }

            filled(radius - 1) { x, y ->
                val point = pos.offset(x, 0, y)
                val maxSearch = 8
                if (world.isAir(point)) {
                    for (dy in BlockPos.betweenClosed(point, point.below(maxSearch - 1))) {
                        val block = world.getBlockState(dy)
                        if (!world.isAir(dy, block)) {
                            setBlockToSnow(world, dy.above())
                            break
                        }
                    }
                } else {
                    for (dy in BlockPos.betweenClosed(point, point.above(maxSearch - 1))) {
                        if (world.isAir(dy)) {
                            val blockBelow = world.getBlockState(dy.below())
                            setBlockToSnow(world, dy)
                            break
                        }
                    }
                }
            }
        }
    }
}
