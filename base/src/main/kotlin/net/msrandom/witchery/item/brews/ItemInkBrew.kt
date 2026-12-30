package net.msrandom.witchery.item.brews

import net.minecraft.core.BlockPos
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.util.removeTarget
import java.util.UUID
import kotlin.math.sqrt

class ItemInkBrew(properties: Properties) : ItemKettleBrew(properties) {
    override fun impact(level: Level, projectile: KettleBrewProjectile, hit: HitResult): Boolean {
        impactInk(level, projectile.blockPosition(), (hit as? EntityHitResult)?.entity, projectile.boundingBox, projectile.owner.brewMastery)
        return true
    }

    override fun triggerTrap(level: Level, pos: BlockPos, entity: Entity, ownerId: UUID?, stack: ItemStack): Boolean {
        impactInk(level, pos, entity, AABB(pos), false)
        return true
    }

    private fun impactInk(world: Level, pos: BlockPos, entity: Entity?, boundingBox: AABB, enhanced: Boolean) {
        val radius = if (enhanced) {
            5.0
        } else {
            4.0
        }

        for (living in world.getEntitiesOfClass(LivingEntity::class.java, boundingBox.inflate(radius, 2.0, radius))) {
            val distance = pos.distSqr(living.blockPosition())

            if (distance >= radius * radius) {
                continue
            }

            var multiplier = 1.0 - sqrt(distance) / radius

            if (living === entity) {
                multiplier = 1.0
            }

            living.addEffect(MobEffectInstance(MobEffects.BLINDNESS, (multiplier * 400.0 + 0.5).toInt(), 0))

            if (living !is Mob) {
                continue
            }

            living.removeTarget()
        }
    }
}
