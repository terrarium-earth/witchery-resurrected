package net.msrandom.witchery.brewing.potion

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.util.Mth
import net.minecraft.world.effect.MobEffectCategory
import net.msrandom.witchery.init.WitcheryMobEffects

class PotionEffectLongevity : MobEffect(MobEffectCategory.BENEFICIAL, 0) {
    override fun applyInstantenousEffect(source: Entity?, thrower: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) {
        if (targetEntity.hasEffect(WitcheryMobEffects.QUEASY)) {
            if (targetEntity.level().random.nextInt(3) == 0) {
                targetEntity.addEffect(MobEffectInstance(MobEffects.BLINDNESS, 2400, 0, true, true))
            } else {
                targetEntity.addEffect(MobEffectInstance(MobEffects.CONFUSION, 6000, 0, true, true))
            }
        } else {
            val potionEffects = targetEntity.activeEffects
            if (!potionEffects.isEmpty()) {
                val newEffects = mutableListOf<MobEffectInstance>()
                val durationBoost = Mth.ceil(effectScale * 3600)
                for (effect in potionEffects) {
                    if (!effect.effect.value().isInstantenous) {
                        val remainingTicks = effect.duration
                        val newDuration = remainingTicks + remainingTicks.coerceAtMost(durationBoost)
                        newEffects.add(MobEffectInstance(effect.effect, newDuration, effect.amplifier, effect.isAmbient, true))
                    }
                }
                targetEntity.removeAllEffects()
                for (potionEffect in newEffects) {
                    targetEntity.addEffect(potionEffect)
                }
                targetEntity.addEffect(MobEffectInstance(WitcheryMobEffects.QUEASY, (3 * 1.coerceAtLeast(4 - amplifier)) * 1200, 0, true, true))
            }
        }
    }

    override fun isInstantenous() = true
}
