package net.msrandom.witchery.brewing.potion

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.tags.FluidTags
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.monster.Blaze
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.util.CircleUtils.filledSphere
import net.msrandom.witchery.util.isBlockBreakable

class PotionCold : WitcheryPotion(0xE9968E), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override fun shouldApplyEffectTickThisTick(duration: Int, amplifier: Int): Boolean {
        val k = 25 shr amplifier
        return k <= 0 || duration % k == 0
    }

    override fun applyEffectTick(entity: LivingEntity, amplifier: Int): Boolean {
        if (entity is Blaze || amplifier >= 2) {
            entity.hurt(entity.damageSources().magic(), 1.0f)
        }

        return true
    }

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
    ) {
        if (world.isBlockBreakable(permissionEntity, playerThrown, position)) {
            filledSphere(amplifier * 2 + 2, trim = 0) { x, y, z ->
                val point = position.offset(x, y, z)
                if (world.getFluidState(point).`is`(FluidTags.WATER)) {
                    world.setBlock(point, Blocks.ICE.defaultBlockState(), Block.UPDATE_ALL)
                }
            }
        }
    }
}
