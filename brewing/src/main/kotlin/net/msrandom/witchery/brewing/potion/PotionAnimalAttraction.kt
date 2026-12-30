package net.msrandom.witchery.brewing.potion

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.TamableAnimal
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.EntityEvent
import net.msrandom.witchery.entity.familiar.isFamiliar
import net.msrandom.witchery.potion.WitcheryPotion

// TODO The 1.7 version had an unused max entities count, restore that?
class PotionAnimalAttraction : WitcheryPotion(MobEffectCategory.BENEFICIAL, 0) {
    override val isFilterable: Boolean
        get() = false

    override fun applyInstantenousEffect(source: Entity?, thrower: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) {
        val radius = amplifier * 16.0 + 16.0
        val bounds = targetEntity.boundingBox.inflate(radius, radius, radius)
        val world = targetEntity.level()

        for (otherEntity in world.getEntitiesOfClass(LivingEntity::class.java, bounds)) {
            if (otherEntity === targetEntity || otherEntity.distanceToSqr(targetEntity) >= radius * radius) {
                continue
            }

            if (otherEntity is TamableAnimal) {
                if (otherEntity.isFamiliar) {
                    continue
                }

                otherEntity.setTame(false, false)
                otherEntity.getNavigation().stop()
                otherEntity.target = null
                otherEntity.ownerUUID = null
                world.broadcastEntityEvent(otherEntity, EntityEvent.TAMING_FAILED)
            }

            if (otherEntity is Mob) {
                if (otherEntity.getNavigation().moveTo(targetEntity.x, targetEntity.y, targetEntity.z, 1.0)) {
                    continue
                }

                otherEntity.getNavigation().createPath(targetEntity, 0)
            }
        }
    }

    override fun isInstantenous() = true
}
