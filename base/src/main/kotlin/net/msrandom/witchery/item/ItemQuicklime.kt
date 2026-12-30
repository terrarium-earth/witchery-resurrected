package net.msrandom.witchery.item

import net.minecraft.core.BlockPos
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.monster.Slime
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.item.brews.ItemKettleBrew
import java.util.UUID

class ItemQuicklime(properties: Properties) : ItemKettleBrew(properties, false) {
    override fun impact(
        level: Level,
        projectile: KettleBrewProjectile,
        hit: HitResult,
    ): Boolean {
        if (hit !is EntityHitResult) {
            return spawnAtLocation(level, hit)
        }

        val caster = projectile.owner
        val livingEntity = hit.entity
        if (livingEntity is LivingEntity) {
            if (!livingEntity.hasEffect(MobEffects.BLINDNESS)) {
                livingEntity.addEffect(MobEffectInstance(MobEffects.BLINDNESS, 60, 0))
            }
            val amount = when {
                livingEntity is Slime -> 4.0f
                livingEntity.health == livingEntity.maxHealth -> 0.5f
                else -> 0.1f
            }
            livingEntity.hurt(level.damageSources().thrown(projectile, caster), amount)
        }

        return spawnAtLocation(level, hit)
    }

    override fun triggerTrap(level: Level, pos: BlockPos, entity: Entity, ownerId: UUID?, stack: ItemStack): Boolean {
        return false
    }
}
