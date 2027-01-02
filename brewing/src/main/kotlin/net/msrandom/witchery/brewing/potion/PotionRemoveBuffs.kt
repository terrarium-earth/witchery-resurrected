package net.msrandom.witchery.brewing.potion

import net.minecraft.core.Holder
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.potion.WitcheryPotion

class PotionRemoveBuffs : WitcheryPotion(MobEffectCategory.HARMFUL, 0), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override val isFilterable get() = false

    override fun applyInstantenousEffect(source: Entity?, thrower: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) {
        val effectsToRemove: MutableList<Holder<MobEffect>> = ArrayList()
        val effects = targetEntity.activeEffects
        for (effect in effects) {
            val potion = effect.effect
            if (isGood(potion.value()) && isCurable(effect) && effect.amplifier <= amplifier) {
                effectsToRemove.add(potion)
            }
        }
        for (effect in effectsToRemove) {
            targetEntity.removeEffect(effect)
        }
    }

    override fun isInstantenous() = true
}
