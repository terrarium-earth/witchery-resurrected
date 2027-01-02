package net.msrandom.witchery.brewing.potion

import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.phys.AABB
import net.msrandom.witchery.brewing.PotionEvents.knockback
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.potion.WitcheryPotion

class PotionKnockback : WitcheryPotion(MobEffectCategory.HARMFUL, 0), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override val isFilterable get() = false

    override fun applyInstantenousEffect(source: Entity?, thrower: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) {
        if (source !== thrower) {
            val position = source?.position() ?: thrower?.position()
            if (position != null) {
                targetEntity.knockback(position, amplifier * effectScale + 1.0, amplifier * 0.2 + 0.5)
            }

            return
        }

        val radius = amplifier + 3.0
        val position = targetEntity.position()
        val entities = targetEntity.level().getEntities(targetEntity, AABB(position.add(-radius, -radius, -radius), position.add(radius, radius, radius)))
        for (entity in entities) {
            if ((entity is LivingEntity || entity is ItemEntity) && targetEntity.distanceToSqr(entity) <= radius * radius) {
                entity.knockback(position, amplifier * effectScale + 1.0, amplifier * 0.2 + 0.5)
            }
        }
    }

    override fun isInstantenous() = true
}
