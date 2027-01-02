package net.msrandom.witchery.brewing.potion

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.monster.Blaze
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.util.CircleUtils.filled
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.isBlockBreakable

class PotionExtinguish : MobEffect(MobEffectCategory.BENEFICIAL, 0), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override fun applyInstantenousEffect(source: Entity?, thrower: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) {
        if (amplifier <= 1 && targetEntity.level().dimensionType().ultraWarm()) {
            return
        }

        if (amplifier > 0 && targetEntity is Blaze) {
            targetEntity.hurt(targetEntity.damageSources().indirectMagic(source, thrower), (amplifier * 4 + 4).toFloat())
        }

        if (targetEntity.isOnFire) {
            targetEntity.clearFire()
        }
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
        if (amplifier <= 1 && world.dimensionType().ultraWarm()) {
            return
        }

        filled(radius - 1) { x, y ->
            for (i in -radius..radius) {
                val point = position.offset(x, i, y)
                val state = world.getBlockState(point)
                if (state.block === Blocks.FIRE && world.checkPermissions(permissionEntity, point, playerThrown)) {
                    world.removeBlock(point, false)
                    world.playSound(null, point, SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 1.0f, 2.0f)
                }
            }
        }
    }

    override fun blockRitualSideEffect(
        caster: Entity?,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        amplifier: Int,
        effectScale: Double,
    ) {
        if (amplifier <= 1 && world.dimensionType().ultraWarm()) {
            return
        }

        filled(5) { x, y ->
            for (i in -1..1) {
                val point = position.offset(x, i, y)
                val state = world.getBlockState(point)
                if (state.block === Blocks.FIRE && world.isBlockBreakable(permissionEntity, true, point, state)) {
                    world.removeBlock(point, false)
                    world.playSound(null, point, SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 1.0f, 2.0f)
                }
            }
        }
    }

    override fun isInstantenous() = true
}
