package net.msrandom.witchery.brewing.dispersal

import net.minecraft.core.BlockPos
import net.minecraft.world.entity.projectile.ThrowableItemProjectile
import net.minecraft.world.level.Level
import net.minecraft.world.phys.BlockHitResult
import net.minecraft.world.phys.EntityHitResult
import net.minecraft.world.phys.HitResult
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.actions.SplashBrewData
import net.msrandom.witchery.brewing.actions.TriggerRitualBrewAction
import net.msrandom.witchery.brewing.block.BrewingBlocks
import net.msrandom.witchery.brewing.block.entity.BrewingTileEntities
import net.msrandom.witchery.brewing.entity.EntityLiquidBrewDroplet
import net.msrandom.witchery.brewing.targetLevel
import net.msrandom.witchery.cauldron.CauldronRitualStatus
import net.msrandom.witchery.cauldron.CauldronRitualStatus.Companion.failure
import net.msrandom.witchery.cauldron.CauldronRitualStatus.Companion.success
import net.msrandom.witchery.util.canReplace
import net.msrandom.witchery.util.findEntity
import net.msrandom.witchery.util.findSourceOwner

class LiquidDispersal : Dispersal {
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
                pos = blockHitResult.getBlockPos().relative(blockHitResult.getDirection())
            }

            HitResult.Type.ENTITY -> {
                pos = (hit as EntityHitResult).getEntity().blockPosition()
            }

            else -> {
                pos = potionEntity.blockPosition()
            }
        }

        val replaceable = canReplace(world, pos, potionEntity.findSourceOwner(), playerThrown)

        if (!replaceable) {
            return
        }

        world.setBlockAndUpdate(pos, BrewingBlocks.liquidBrew.defaultBlockState())
        val liquid = BrewingTileEntities.liquidBrew.getBlockEntity(world, pos)
        liquid?.setData(brewData, potionEntity.owner)
    }

    override fun updateRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        ritualData: TriggerRitualBrewAction.Ritual.Data,
        covenSize: Int
    ): CauldronRitualStatus {
        val target = ritualData.mainTarget(cauldron)
        val pos = target.pos()
        val targetLevel = cauldron.targetLevel(target) ?: return failure(CauldronRitualStatus.Failure.OTHER_FAILURE)

        val radius = ritualData.extent * 8 + 16
        val radiusSqr = radius * radius

        val baseQuantity = radius / 4
        val quantity = baseQuantity + targetLevel.random.nextInt(baseQuantity)

        val possibleSpace = targetLevel.maxBuildHeight - targetLevel.seaLevel
        val baseHeight = targetLevel.seaLevel + possibleSpace * 0.1925f
        val bonusHeight = possibleSpace * 0.1f

        for (i in 0..<quantity) {
            val x = pos.x - radius + targetLevel.random.nextInt(radius * 2) + 0.5
            val y = (baseHeight + targetLevel.random.nextFloat() * bonusHeight).toDouble()
            val z = pos.z - radius + targetLevel.random.nextInt(radius * 2) + 0.5

            if (pos.distToCenterSqr(x, pos.y + 0.5, z) > radiusSqr) {
                continue
            }

            val entity = EntityLiquidBrewDroplet(
                targetLevel,
                x,
                y,
                z,
                ritualData.effects,
                cauldron.color,
            )

            entity.ownerUUID = cauldron.ritualInitiatorId

            targetLevel.addFreshEntity(entity)
        }

        return success(cauldron.ritualStage >= ritualData.linger * 5 + AbstractTileEntityWitchCauldron.INITIAL_RITUAL_STAGES + 10)
    }
}
