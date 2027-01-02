package net.msrandom.witchery.brewing.potion

import net.minecraft.tags.EntityTypeTags
import net.minecraft.util.Mth
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.potion.WitcheryPotion

class PotionInsectbane : WitcheryPotion(MobEffectCategory.HARMFUL, 0), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override val isFilterable get() = false

    override fun applyInstantenousEffect(source: Entity?, thrower: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) {
        if (targetEntity.type.`is`(EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS)) {
            targetEntity.hurt(
                targetEntity.damageSources().indirectMagic(source, thrower),
                Mth.ceil((10 shl amplifier) * effectScale).toFloat()
            )
        } else {
            targetEntity.hurt(targetEntity.damageSources().indirectMagic(source, thrower), Mth.ceil((3 shl amplifier) * effectScale).toFloat())
        }
    }

    override fun isInstantenous() = true
}
