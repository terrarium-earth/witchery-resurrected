package net.msrandom.witchery.mutations.item

import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.world.entity.LivingEntity
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.item.ItemStack
import net.minecraft.world.phys.HitResult
import net.minecraft.world.level.Level
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.mutations.entity.Owl
import net.msrandom.witchery.item.brews.ItemKettleBrew
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch
import java.util.UUID

class ItemBodegaBrew(properties: Properties) : ItemKettleBrew(properties) {
    override fun impact(level: Level, projectile: KettleBrewProjectile, hit: HitResult): Boolean {
        if (hit !is EntityHitResult) {
            return spawnAtLocation(level, hit)
        }

        val entity = hit.entity

        if (entity !is LivingEntity) {
            return spawnAtLocation(level, hit)
        }

        spawnOwls(level, entity, projectile.position())

        return true
    }

    override fun triggerTrap(level: Level, pos: BlockPos, entity: Entity, ownerId: UUID?, stack: ItemStack): Boolean {
        if (entity !is LivingEntity) {
            return false
        }

        spawnOwls(level, entity, pos.bottomCenter)
        return true
    }

    private fun spawnOwls(level: Level, entity: LivingEntity, pos: Vec3) {
        repeat(level.random.nextInt(2) + 3) {
            val owl = Owl(level)

            owl.moveTo(
                entity.x - level.random.nextInt(5) + 2.0,
                entity.y + entity.bbHeight.toDouble() + level.random.nextInt(2).toDouble() + 1.0,
                entity.z - level.random.nextInt(5) + 2.0,
                0.0f,
                0.0f,
            )

            owl.brain.setMemory(MemoryModuleType.ATTACK_TARGET, entity)
            owl.setLifetime(400)
            level.addFreshEntity(owl)
            owl.playSound(SoundEvents.ENDERMAN_TELEPORT, 0.5f, owl.randomPitch)
            level.addNewParticles(ParticleTypes.POOF, pos.x, pos.y, pos.z, xOffset = 2.0)
        }
    }
}
