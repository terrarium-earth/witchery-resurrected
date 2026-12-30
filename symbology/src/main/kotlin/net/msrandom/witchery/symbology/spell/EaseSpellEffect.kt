package net.msrandom.witchery.symbology.spell

import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level
import net.minecraft.world.phys.EntityHitResult
import net.msrandom.witchery.spell.SpellEffect
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch
import kotlin.math.min

class EaseSpellEffect : SpellEffect(1) {
    override fun perform(world: Level, player: Player, level: Int) {
        val radius = ((level - 1) * 2.0).coerceAtMost(4.0)

        applyEntityEffect(world, EntityHitResult(player), player, radius) { target ->
            val hasFood = target is Player

            val currentFood = if (hasFood) {
                target.foodData.foodLevel
            } else {
                5
            }

            if (currentFood > 1 && target.health < target.maxHealth) {
                target.heal(min(5, currentFood).toFloat())
                if (hasFood) {
                    target.foodData.eat(-min(5, currentFood), 0.0f)
                }
                if (!target.hasEffect(MobEffects.CONFUSION)) {
                    target.addEffect(MobEffectInstance(MobEffects.CONFUSION, 80))
                }
                target.level().playSound(
                    null,
                    target.blockPosition(),
                    SoundEvents.SLIME_JUMP_SMALL,
                    SoundSource.PLAYERS,
                    0.5f,
                    target.randomPitch
                )
                world.addNewParticles(ParticleTypes.SPLASH, target.x, target.y, target.z, 0.0, 20)
            }
        }
    }
}
