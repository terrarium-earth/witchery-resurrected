package net.msrandom.witchery.brewing.dispersal

import net.msrandom.witchery.brewing.WitcheryBrewing
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.level.Level
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.WitcheryBrewing.Companion.increaseThrowingSkill
import net.msrandom.witchery.brewing.actions.BrewDataBuilder
import net.msrandom.witchery.brewing.actions.SplashBrewData
import net.msrandom.witchery.brewing.actions.TriggerRitualBrewAction
import net.msrandom.witchery.brewing.entity.AreaBrewEffectCloud
import net.msrandom.witchery.cauldron.CauldronRitualStatus
import net.msrandom.witchery.extensions.get
import net.msrandom.witchery.util.findEntity
import net.msrandom.witchery.util.findSourceOwner
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

class InstantDispersal : Dispersal {
    override fun durationScale(brewData: BrewDataBuilder, linger: Int, capacityUsed: Int) = if (linger > 0) {
        0.5
    } else {
        1.0
    }

    override fun impact(
        world: Level,
        hit: HitResult,
        brewData: SplashBrewData,
        potionEntity: ThrowableItemProjectile,
        playerThrown: Boolean
    ) {
        val thrower = potionEntity.owner

        if (brewData.linger > 0) {
            val entity = AreaBrewEffectCloud(world, potionEntity.x, potionEntity.y, potionEntity.z, brewData, thrower)

            entity.ownerUUID = potionEntity.ownerUUID

            world.addFreshEntity(entity)

            return
        }

        val throwingSkill = if (thrower is Player) {
            WitcheryBrewing.THROWING_SKILL[thrower]
        } else {
            0
        }

        val throwingSkillEffect = throwingSkill / 100.0

        val radius = brewData.extent + throwingSkillEffect * 3.0 + 3.0

        val position = potionEntity.blockPosition()

        val box = AABB(
            position.x - radius,
            position.y - radius * 0.5,
            position.z - radius,
            position.x + radius,
            position.y + radius * 0.5,
            position.z + radius,
        )

        val hitEntity = (hit as? EntityHitResult)?.entity

        if (hitEntity != null && thrower is Player && throwingSkill < 100 && world.random.nextInt(2.0.pow(throwingSkill / 30 + 1).toInt()) == 0) {
            thrower.increaseThrowingSkill(throwingSkill)
        }

        for (targetEntity in world.getEntitiesOfClass(LivingEntity::class.java, box)) {
            val distanceSq = position.distToCenterSqr(targetEntity.position())
            if (distanceSq <= radius * radius) {
                val directHit = targetEntity == hitEntity

                if (directHit) {
                    brewData.effects.forEach {
                        it.directlyAffectEntity(potionEntity, thrower, targetEntity)
                    }
                } else {
                    val effectScale = (1.0 - (sqrt(distanceSq) / radius)).coerceAtLeast(throwingSkillEffect)

                    brewData.effects.forEach {
                        it.weaklyAffectEntity(potionEntity, thrower, targetEntity, effectScale, effectScale)
                    }
                }
            }
        }

        if (hit.type == HitResult.Type.BLOCK) {
            hit as BlockHitResult

            brewData.effects.forEach {
                it.affectBlock(
                    potionEntity,
                    thrower,
                    playerThrown,
                    potionEntity.findSourceOwner(),
                    world,
                    hit.blockPos,
                    hit.direction,
                    radius.roundToInt(),
                )
            }
        }
    }

    override fun updateRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        ritualData: TriggerRitualBrewAction.Ritual.Data,
        covenSize: Int
    ): CauldronRitualStatus {
        var status = CauldronRitualStatus.success(true)

        ritualData.effects.forEach {
            it.blockRitual(cauldron, ritualData, covenSize)?.let {
                status = it
            }
        }

        return status
    }
}
