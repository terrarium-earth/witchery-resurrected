package net.msrandom.witchery.potion

import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.msrandom.witchery.util.pushTowards

class PotionFrogsTongue : WitcheryPotion(MobEffectCategory.HARMFUL, 0) {
    override val isFilterable get() = false

    override fun applyInstantenousEffect(source: Entity?, thrower: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) {
        if (amplifier > 0 && thrower != null) {
            targetEntity.pushTowards(thrower.position(), 0.05, 0.0)
        } else {
            val impactLocation = if (source !== thrower) {
                source?.position() ?: thrower?.position() ?: targetEntity.position()
            } else {
                targetEntity.position()
            }
            targetEntity.pushTowards(impactLocation, 0.05, 0.0)
        }
    }

    override fun isInstantenous() = true
}
