package net.msrandom.witchery.brewing.potion

import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.TamableAnimal
import net.minecraft.core.BlockPos
import net.minecraft.util.Mth
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.effect.MobEffectCategory
import net.minecraft.world.entity.EntityEvent
import net.msrandom.witchery.brewing.actions.effects.WitcheryBrewPotion
import net.msrandom.witchery.entity.familiar.isFamiliar
import net.msrandom.witchery.potion.WitcheryPotion
import net.msrandom.witchery.util.isAir

class PotionAnimalRepulsion : WitcheryPotion(MobEffectCategory.HARMFUL, 0), WitcheryBrewPotion {
    override val effect: MobEffect
        get() = this

    override val isFilterable get(): Boolean {
        return false
    }

    override fun applyInstantenousEffect(source: Entity?, indirectSource: Entity?, targetEntity: LivingEntity, amplifier: Int, effectScale: Double) {
        val radius = amplifier * 16.0 + 16.0
        val radiusSq = radius * radius
        val bounds = targetEntity.boundingBox.inflate(radius, radius, radius)
        val world = targetEntity.level()

        for (otherEntity in world.getEntitiesOfClass(LivingEntity::class.java, bounds)) {
            if (otherEntity === targetEntity || otherEntity.distanceToSqr(targetEntity) >= radiusSq) {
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

            if (otherEntity !is Mob) {
                continue
            }

            val minimumDistance = 6

            val xSign = if (world.random.nextBoolean()) {
                1
            } else {
                -1
            }

            val zSign = if (world.random.nextBoolean()) {
                1
            } else {
                -1
            }

            val xDistance = Mth.nextInt(world.random, minimumDistance, minimumDistance * 2 - 1)
            val zDistance = Mth.nextInt(world.random, minimumDistance, minimumDistance * 2 - 1)
            val newX = Mth.floor(targetEntity.x) + xSign * xDistance
            val newZ = Mth.floor(targetEntity.z) + zSign * zDistance

            var newY = world.seaLevel - 1
            while (!world.isAir(BlockPos(newX, newY + 1, newZ))) {
                ++newY
            }

            if (otherEntity.getNavigation().moveTo(newX.toDouble(), newY.toDouble(), newZ.toDouble(), 1.0)) {
                continue
            }

            otherEntity.teleportTo(newX + 0.5, newY.toDouble(), newZ + 0.5)
        }
    }

    override fun isInstantenous() = true
}
