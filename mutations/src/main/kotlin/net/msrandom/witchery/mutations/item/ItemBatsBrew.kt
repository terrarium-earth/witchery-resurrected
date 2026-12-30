package net.msrandom.witchery.mutations.item

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.effect.MobEffects
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.entity.KettleBrewProjectile
import net.msrandom.witchery.init.withoutLoot
import net.msrandom.witchery.item.brews.ItemKettleBrew
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch
import net.msrandom.witchery.util.removeTarget
import java.util.UUID
import kotlin.math.sqrt

class ItemBatsBrew(properties: Properties) : ItemKettleBrew(properties) {
    override fun impact(world: Level, projectile: KettleBrewProjectile, hit: HitResult): Boolean {
        val brewMastery = projectile.owner.brewMastery

        when (hit) {
            is BlockHitResult -> {
                if (hit.type == HitResult.Type.BLOCK) {
                    this.explodeBats(world, hit.blockPos, hit.direction, brewMastery)
                }
            }
            is EntityHitResult -> this.explodeBats(world, hit.entity.blockPosition(), null, brewMastery)
        }

        val hitEntity = (hit as? EntityHitResult)?.entity

        val r = if (brewMastery) {
            4.0
        } else {
            3.0
        }

        for (entity in world.getEntitiesOfClass(LivingEntity::class.java, projectile.boundingBox.inflate(r, 2.0, r))) {
            val distance = entity.distanceToSqr(projectile)

            if (distance >= r * r) {
                continue
            }

            val powerReduction = if (entity == hitEntity) {
                0.0
            } else {
                sqrt(distance) / r
            }

            val power = 1.0 - powerReduction

            entity.addEffect(MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, (power * 100.0 + 0.5).toInt(), 5))

            if (entity !is Mob) {
                continue
            }

            entity.removeTarget()
        }

        return true
    }

    override fun triggerTrap(level: Level, pos: BlockPos, entity: Entity, ownerId: UUID?, stack: ItemStack): Boolean {
        explodeBats(level, pos, null, false)

        if (entity is LivingEntity) {
            entity.addEffect(MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 5))
        }

        if (entity is Mob) {
            entity.removeTarget()
        }

        return true
    }

    private fun explodeBats(world: Level, pos: BlockPos, side: Direction?, brewMastery: Boolean) {
        var p = if (side == null) {
            pos
        } else {
            pos.relative(side)
        }

        if (side == Direction.UP && !world.getBlockState(BlockPos(p.x, pos.y, p.z)).isSolid) {
            p = p.below()
        }

        val count = if (brewMastery) {
            14
        } else {
            10
        }

        repeat(count) {
            val bat = EntityType.BAT.create(world)!!
            bat.withoutLoot()
            bat.moveTo(p.x.toDouble(), p.y.toDouble(), p.z.toDouble(), 0.0f, 0.0f)
            world.addFreshEntity(bat)
        }

        // TODO subtitles
        world.playSound(null, 0.5 + p.x, 0.5 + p.y, 0.5 + p.y, SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.5f, world.randomPitch)
        world.addNewParticles(ParticleTypes.EXPLOSION, p.x + 0.5, p.y + 0.5, p.y + 0.5, 0.0, 40, 3.0, 3.0)
    }
}
