package net.msrandom.witchery.brewing.potion

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.integration.IntegrationManager.reduceMagicPower
import net.msrandom.witchery.potion.WitcheryPotion

class PotionDrainMagic : WitcheryPotion(MobEffectCategory.HARMFUL, 0), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override val isFilterable get() = false

    override fun applyInstantenousEffect(source: Entity?, thrower: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) =
        reduceMagicPower(targetEntity, ((amplifier + 1) * effectScale * 0.25).toFloat())

    override fun isInstantenous() = true
}
