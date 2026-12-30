package net.msrandom.witchery.brewing.dispersal

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.minecraft.world.phys.AABB
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.actions.SplashBrewData
import net.msrandom.witchery.brewing.actions.TriggerRitualBrewAction
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.msrandom.witchery.brewing.block.entity.BrewingTileEntities
import net.msrandom.witchery.brewing.targetLevel
import net.msrandom.witchery.cauldron.CauldronRitualStatus
import net.msrandom.witchery.cauldron.CauldronRitualStatus.Companion.failure
import net.msrandom.witchery.cauldron.CauldronRitualStatus.Companion.success
import net.msrandom.witchery.util.canReplace
import net.msrandom.witchery.util.CircleUtils.hollow
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.findEntity
import net.msrandom.witchery.util.findSourceOwner
import net.msrandom.witchery.util.isAir

class GasDispersal : Dispersal {
    override fun impact(
        world: Level,
        hit: HitResult,
        brewData: SplashBrewData,
        potionEntity: ThrowableItemProjectile,
        playerThrown: Boolean,
    ) {
        val pos: BlockPos?
        when (hit.type) {
            HitResult.Type.BLOCK -> {
                val blockHitResult = hit as BlockHitResult
                pos = blockHitResult.blockPos.relative(blockHitResult.direction)
            }

            HitResult.Type.ENTITY -> {
                pos = (hit as EntityHitResult).entity.blockPosition()
            }

            else -> {
                pos = potionEntity.blockPosition()
            }
        }

        val replaceable = canReplace(world, pos, potionEntity.findSourceOwner(), playerThrown)
        if (replaceable) {
            world.setBlock(pos, BrewingBlocks.gasBrew.defaultBlockState(), Block.UPDATE_ALL)
            val gas = BrewingTileEntities.gasBrew.getBlockEntity(world, pos)
            gas?.setData(brewData, potionEntity.owner)
        }
    }

    override fun updateRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        ritualData: TriggerRitualBrewAction.Ritual.Data,
        covenSize: Int
    ): CauldronRitualStatus {
        val target = ritualData.mainTarget(cauldron)

        val targetWorld: ServerLevel = cauldron.targetLevel(target) ?: return failure(CauldronRitualStatus.Failure.OTHER_FAILURE)

        val height = 8

        hollow(cauldron.ritualStage - AbstractTileEntityWitchCauldron.INITIAL_RITUAL_STAGES - 1) { x, y ->
            var pos: BlockPos? = null

            for (i in 0..<height) {
                if (!targetWorld.getBlockState(target.pos().offset(x, i, y)).isAir && targetWorld.isAir(target.pos().offset(x, i + 1, y))) {
                    pos = target.pos()
                    break
                }
                if (i > 0 && !targetWorld.getBlockState(target.pos().offset(x, -i, y)).isAir && targetWorld.isAir(target.pos().offset(x, 1 - i, y))) {
                    pos = target.pos()
                    break
                }
            }

            if (pos == null) {
                return@hollow
            }

            targetWorld.addNewParticles(
                ParticleTypes.EFFECT,
                pos.x + 0.5,
                pos.y + 1.0,
                pos.z + 0.5,
            )

            if (targetWorld.random.nextDouble() < 0.01) {
                ritualData.effects.forEach { effect ->
                    effect.blockRitualSideEffect(
                        null,
                        cauldron.ritualInitiator,
                        targetWorld,
                        pos,
                        Direction.UP,
                        covenSize,
                        0.0
                    )
                }
            }

            val radius = 1.5

            val bounds = AABB(
                pos.x - radius + 0.5,
                pos.y - radius + 0.5,
                pos.z - radius + 0.5,
                pos.x + radius + 0.5,
                pos.y + radius + 0.5,
                pos.z + radius + 0.5,
            )

            val radiusSq = radius * radius
            val entities = targetWorld.getEntitiesOfClass(LivingEntity::class.java, bounds) {
                it.distanceToSqr(pos.x + 0.5, it.y, pos.z + 0.5) <= radiusSq
            }

            for (entity in entities) {
                ritualData.effects.forEach { effect ->
                    effect.entityRitualSideEffect(
                        null,
                        entity,
                        covenSize
                    )
                }
            }
        }

        return success(cauldron.ritualStage >= ritualData.extent * 8 + AbstractTileEntityWitchCauldron.INITIAL_RITUAL_STAGES + 8)
    }
}
