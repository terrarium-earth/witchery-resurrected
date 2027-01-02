package net.msrandom.witchery.brewing.potion

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion

class PotionAirHike : MobEffect(MobEffectCategory.BENEFICIAL, 0), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override fun applyInstantenousEffect(source: Entity?, thrower: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) {
        val motionY = amplifier * 0.2 + 0.6
        val deltaMovement = Vec3(0.0, motionY, 0.0)

        targetEntity.fallDistance = 0.0f
        targetEntity.deltaMovement = deltaMovement
        targetEntity.hurtMarked = true
    }

    override fun isInstantenous() = true
}
