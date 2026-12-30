package net.msrandom.witchery.item.brews

import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.boss.enderdragon.EnderDragon
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.HitResult
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.entity.monster.EntityHornedHuntsman
import java.util.UUID
import kotlin.math.sqrt

class ItemFrogsTongueBrew(properties: Properties) : ItemKettleBrew(properties) {
    override fun impact(level: Level, projectile: KettleBrewProjectile, hit: HitResult): Boolean {
        val caster = projectile.owner as? LivingEntity?

        if (level.isClientSide || caster == null) {
            return true
        }

        val r = 4.0
        for (livingEntity in level.getEntitiesOfClass(LivingEntity::class.java, projectile.boundingBox.inflate(r, 2.0, r))) {
            val distanceSq = livingEntity.distanceToSqr(projectile.x, projectile.y, projectile.z)
            if (distanceSq < r * r && livingEntity !== caster) {
                this.pull(livingEntity, caster.x, caster.y, caster.z)
            }
        }

        return true
    }

    override fun triggerTrap(level: Level, pos: BlockPos, entity: Entity, ownerId: UUID?, stack: ItemStack): Boolean {
        return false
    }

    private fun pull(entity: Entity, x: Double, y: Double, z: Double) {
        // TODO Tag
        if (entity is EnderDragon || entity is EntityHornedHuntsman) {
            return
        }

        val dx = x - entity.x
        val dy = y - entity.y
        val dz = z - entity.z
        val distance = sqrt(dx * dx + dy * dy + dz * dz)
        val pullStrength = 0.1f + 0.05.toFloat()
        val mx = dx / distance * pullStrength.toDouble() * distance
        val my = 0.4
        val mz = dz / distance * pullStrength.toDouble() * distance
        val deltaMovement = Vec3(mx, my, mz)

        if (entity is LivingEntity) {
            entity.addEffect(MobEffectInstance(MobEffects.JUMP, 20, 1))
        }

        entity.deltaMovement = deltaMovement
        entity.hurtMarked = true
    }
}
