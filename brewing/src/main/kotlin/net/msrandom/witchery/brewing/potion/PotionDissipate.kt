package net.msrandom.witchery.brewing.potion

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.Entity
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.LiquidBlock
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.util.CircleUtils.filled
import net.msrandom.witchery.util.allowedToSet
import net.msrandom.witchery.util.isBlockBreakable
import net.msrandom.witchery.util.isOf

class PotionDissipate : WitcheryPotion(MobEffectCategory.HARMFUL, 0), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override val isFilterable get() = false

    /* TODO (necromancy)
        override fun applyInstantenousEffect(source: Entity?, thrower: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) {
            (targetEntity as? Ghost)?.hurt(level.damageSources().indirectMagic(source, thrower), amplifier * 5f + 5f)
        }*/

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
        filled(radius - 1) { x, y ->
            for (i in -radius..radius) {
                val point = position.offset(x, i, y)
                val state = world.getBlockState(point)
                if (state.isOf(BrewingBlocks.gasBrew)) {
                    if (world.isBlockBreakable(permissionEntity, playerThrown, point)) {
                        world.removeBlock(point, false)
                        world.playSound(null, point, SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 1.0f, 2.0f)
                    }
                } else if (amplifier >= 1) {
                    val fluidState = state.fluidState

                    if (!fluidState.isEmpty && fluidState.fluidType.isLighterThanAir && world.isBlockBreakable(permissionEntity, playerThrown, point) && world.allowedToSet(permissionEntity, playerThrown, point)) {
                        world.removeBlock(point, false)
                        world.playSound(null, point, SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 1.0f, 2.0f)
                    }
                }
            }
        }
    }

    override fun isInstantenous() = true
}
