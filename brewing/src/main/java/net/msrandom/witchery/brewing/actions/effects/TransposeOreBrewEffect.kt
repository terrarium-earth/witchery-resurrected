package net.msrandom.witchery.brewing.actions.effects

import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.HolderSet
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.core.registries.Registries
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Block
import net.msrandom.witchery.block.entity.AbstractTileEntityWitchCauldron
import net.msrandom.witchery.brewing.actions.TriggerRitualBrewAction
import net.msrandom.witchery.brewing.targetLevel
import net.msrandom.witchery.cauldron.CauldronRitualStatus
import net.msrandom.witchery.cauldron.CauldronRitualStatus.Companion.failure
import net.msrandom.witchery.cauldron.CauldronRitualStatus.Companion.success
import net.msrandom.witchery.rite.effect.RiteEffectTransposeOres
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.checkPermissions
import net.msrandom.witchery.util.randomPitch
import kotlin.math.max
import kotlin.math.min

class TransposeOreBrewEffect : BrewEffect(0) {
    override fun affectBlock(
        thrower: Entity?,
        playerThrown: Boolean,
        permissionEntity: Entity?,
        world: Level,
        position: BlockPos,
        side: Direction,
        radius: Int,
        amplifier: Int,
        duration: Int,
        stack: ItemStack,
    ) {
        val depth = ((radius + amplifier) * world.height) / 256
        this.transposeOres(world, position, thrower, playerThrown, radius, depth, amplifier)
    }

    override fun blockRitual(
        cauldron: AbstractTileEntityWitchCauldron,
        ritualData: TriggerRitualBrewAction.Ritual.Data,
        duration: Int,
        covenSize: Int,
        stack: ItemStack,
        amplifier: Int,
    ): CauldronRitualStatus {
        val target = ritualData.mainTarget(cauldron)
        val world = cauldron.targetLevel(target) ?: return failure(CauldronRitualStatus.Failure.OTHER_FAILURE)

        val position = target.pos()

        val radius = covenSize + ritualData.extent + 3
        val extraDepth = world.height / 64
        val maxDepth = covenSize * (amplifier + 1) * extraDepth
        val initialDepth = (cauldron.ritualStage - AbstractTileEntityWitchCauldron.INITIAL_RITUAL_STAGES - 1) * extraDepth
        val depthReached = (cauldron.ritualStage - AbstractTileEntityWitchCauldron.INITIAL_RITUAL_STAGES) * extraDepth

        this.transposeOres(
            world,
            position.below(initialDepth),
            cauldron.ritualInitiator,
            true,
            radius,
            extraDepth,
            max(covenSize, amplifier)
        )

        world.playSound(
            null,
            position.x.toDouble(),
            position.y.toDouble(),
            position.z.toDouble(),
            SoundEvents.FIREWORK_ROCKET_BLAST,
            SoundSource.NEUTRAL,
            0.5f,
            world.randomPitch,
        )

        world.addNewParticles(
            ParticleTypes.FLAME,
            position.x + 0.5,
            position.y.toDouble(),
            position.z + 0.5,
        )

        return success(depthReached >= maxDepth)
    }

    private fun transposeOres(world: Level, pos: BlockPos, entity: Entity?, playerThrown: Boolean, radius: Int, depth: Int, amplifier: Int) {
        if (world.isClientSide) {
            return
        }

        val registryAccess = world.registryAccess()
        val holderGetter = registryAccess.asGetterLookup().lookupOrThrow(Registries.BLOCK)
        val lookup = registryAccess.lookupOrThrow(Registries.BLOCK)
        val predicates = RiteEffectTransposeOres.defaultOreTranspose(holderGetter, lookup)

        val index = if (amplifier < 2) amplifier else amplifier - 1
        val maxIndex = min(predicates.size - 1, index)

        for (p in BlockPos.betweenClosed(pos.offset(-radius, -depth, -radius), pos.offset(radius, radius, radius))) {
            dropBlock(world, pos, p, entity, playerThrown, predicates, maxIndex)
        }
    }

    private fun dropBlock(
        level: Level,
        currentPos: BlockPos,
        blockPos: BlockPos,
        entity: Entity?,
        playerThrown: Boolean,
        predicates: Array<HolderSet<Block>>,
        maxIndex: Int,
    ) {
        val state = level.getBlockState(blockPos)

        for (i in maxIndex downTo 0) {
            if (!state.`is`(predicates[i])) {
                continue
            }

            if (!level.checkPermissions(entity, blockPos, playerThrown)) {
                return
            }

            RiteEffectTransposeOres.transposeOre(
                level,
                blockPos,
                state,
                entity
            ) { stack ->
                val itemEntity = ItemEntity(
                    level,
                    currentPos.x + 0.5,
                    currentPos.y + 0.5,
                    currentPos.z + 0.5,
                    stack,
                )

                level.addFreshEntity(itemEntity)
            }

            break
        }
    }
}
