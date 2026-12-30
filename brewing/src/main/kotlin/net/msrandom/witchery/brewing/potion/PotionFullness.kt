package net.msrandom.witchery.brewing.potion

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.effect.MobEffectInstance

class PotionFullness : MobEffect(MobEffectCategory.BENEFICIAL, 0) {
    override fun applyInstantenousEffect(source: Entity?, thrower: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) {
        if (targetEntity is Player) {
            val minLevel = amplifier * 2 + 6
            targetEntity.foodData.eat(minLevel, minLevel.toFloat())
        } else {
            targetEntity.addEffect(MobEffectInstance(MobEffects.REGENERATION, 600, amplifier))
        }
    }

    override fun isInstantenous() = true
}
