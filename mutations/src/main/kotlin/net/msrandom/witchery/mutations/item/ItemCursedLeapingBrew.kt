package net.msrandom.witchery.mutations.item

import net.minecraft.core.BlockPos
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.Entity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.HitResult
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.Vec3
import net.minecraft.world.phys.shapes.CollisionContext
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.item.brews.ItemKettleBrew
import java.util.UUID
import kotlin.math.sqrt

class ItemCursedLeapingBrew(properties: Properties) : ItemKettleBrew(properties) {
    override fun impact(level: Level, projectile: KettleBrewProjectile, hit: HitResult): Boolean {
        val victim = (hit as? EntityHitResult)?.entity

        apply(level, projectile.boundingBox, projectile.position(), victim)

        return true
    }

    override fun triggerTrap(level: Level, pos: BlockPos, entity: Entity, ownerId: UUID?, stack: ItemStack): Boolean {
        val boundingBox = level
            .getBlockState(pos)
            .getShape(level, pos, CollisionContext.of(entity))
            .bounds()
            .move(pos)

        apply(level, boundingBox, pos.bottomCenter, entity)

        return true
    }

    private fun apply(level: Level, boundingBox: AABB, source: Vec3, victim: Entity?) {
        val r = 5.0
        val box = boundingBox.inflate(r, 2.0, r)

        for (entity in level.getEntitiesOfClass(LivingEntity::class.java, box)) {
            val distance = entity.distanceToSqr(source)

            if (distance >= r * r) {
                continue
            }

            val powerReduction = if (entity === victim) {
                0.0
            } else {
                sqrt(distance) / r * 0.25
            }

            val power = 1.0 - powerReduction
            val leap = power * 1.6
            entity.addEffect(MobEffectInstance(MobEffects.JUMP, 200, 3))

            val deltaMovement = entity.deltaMovement.add(0.0, leap, 0.0)

            entity.deltaMovement = deltaMovement
            entity.hurtMarked = true
        }
    }
}
