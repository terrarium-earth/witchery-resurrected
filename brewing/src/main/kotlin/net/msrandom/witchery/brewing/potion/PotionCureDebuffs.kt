package net.msrandom.witchery.brewing.potion

import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.particles.ColorParticleOption
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.brewing.actions.TriggerEntityRitualBrewAction
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.minus
import net.msrandom.witchery.util.plus
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.checkPermissions

class PotionCureDebuffs : MobEffect(MobEffectCategory.BENEFICIAL, 0), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override fun applyInstantenousEffect(source: Entity?, thrower: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) {
        val effectsToRemove = mutableListOf<Holder<MobEffect>>()
        val effects = targetEntity.activeEffects

        for (instance in effects) {
            val effect = instance.effect

            if (WitcheryPotion.isGood(effect.value())) {
                continue
            }

            if (WitcheryPotion.isCurable(instance) && instance.amplifier <= amplifier) {
                effectsToRemove.add(effect)
            }

            if (effect !== BrewingPotions.disease || amplifier < 2) {
                continue
            }

            effectsToRemove.add(effect)

            if (amplifier < 3) {
                continue
            }

            val radius = 9
            for (pos in BlockPos.betweenClosed(targetEntity.blockPosition() - radius, targetEntity.blockPosition() + radius)) {
                val state = targetEntity.level().getBlockState(pos)
                if (state.`is`(BrewingBlocks.disease) && targetEntity.level().checkPermissions(thrower, pos, true)) {
                    targetEntity.level().removeBlock(pos, false)
                }
            }
        }

        for (effect in effectsToRemove) {
            targetEntity.removeEffect(effect)
        }
    }

    override fun entityRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        ritualData: TriggerEntityRitualBrewAction.Ritual.Data,
        victim: LivingEntity,
        amplifier: Int
    ) {
        val effectsToRemove: MutableList<MobEffectInstance> = ArrayList()
        val effectsToAdd: MutableList<MobEffectInstance> = ArrayList()

        val effects = victim.activeEffects
        for (instance in effects) {
            val effect = instance.effect

            if (WitcheryPotion.isGood(effect.value())) {
                continue
            }

            if (instance.amplifier < amplifier) {
                effectsToRemove.add(instance)
                if (victim.level().random.nextDouble() >= 0.01) {
                    continue
                }

                effectsToAdd.add(MobEffectInstance(effect, instance.duration, instance.amplifier + 1))
            } else if (instance.amplifier == amplifier) {
                effectsToRemove.add(instance)
                if (victim.level().random.nextDouble() >= 0.25) {
                    continue
                }

                effectsToAdd.add(MobEffectInstance(effect, instance.duration, instance.amplifier + 1))
            } else {
                effectsToRemove.add(instance)

                if (victim.level().random.nextDouble() >= 0.75) {
                    continue
                }

                effectsToAdd.add(MobEffectInstance(effect, instance.duration, instance.amplifier + 1))
            }
        }

        for (effect in effectsToRemove) {
            victim.removeEffect(effect.effect)
        }

        for (effect in effectsToAdd) {
            victim.addEffect(effect)
        }

        if (effectsToAdd.isEmpty()) {
            victim.level().playSound(null, victim.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.NEUTRAL, 0.5f, victim.randomPitch)
            victim.level().addNewParticles(ParticleTypes.EFFECT, victim.x, victim.y, victim.z, xOffset = 0.5, yOffset = 2.0)
        } else {
            victim.level().playSound(null, victim.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.NEUTRAL, 0.5f, victim.randomPitch)
            victim.level().addNewParticles(ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0), victim.x, victim.y, victim.z, xOffset = 0.5, yOffset = 2.0)
        }
    }

    override fun isInstantenous() = true
}
