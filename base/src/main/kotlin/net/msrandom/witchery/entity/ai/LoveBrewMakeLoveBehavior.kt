package net.msrandom.witchery.entity.ai

import com.google.common.collect.ImmutableMap
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.behavior.Behavior
import net.minecraft.world.entity.ai.behavior.BehaviorUtils
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities
import net.minecraft.world.entity.schedule.Activity
import net.msrandom.witchery.util.addNewParticles
import java.util.*
import java.util.function.BiFunction
import java.util.function.Predicate

class LoveBrewMakeLoveBehavior<T : PathfinderMob>(
    private val getBreedOffspring: BiFunction<ServerLevel, PathfinderMob, T?>,
    private val isValidBreedTarget: Predicate<PathfinderMob>,
) : Behavior<T>(
    ImmutableMap.of(
        MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
        MemoryStatus.VALUE_PRESENT,
        MemoryModuleType.WALK_TARGET,
        MemoryStatus.REGISTERED,
        MemoryModuleType.LOOK_TARGET,
        MemoryStatus.REGISTERED,
    ),
    350,
    350,
) {
    private var breedTarget: PathfinderMob? = null
    private var birthTimestamp: Long = 0

    override fun checkExtraStartConditions(level: ServerLevel, owner: T): Boolean {
        if (!isValidBreedTarget.test(owner)) {
            return false
        }

        val target =
            owner.getBrain()
                .getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .get()
                .findClosest { entity ->
                    entity is PathfinderMob && isValidBreedTarget.test(entity) && entity.closerThan(owner, 10.0)
                }

        if (target.isPresent) {
            breedTarget = target.get() as PathfinderMob
            return true
        }

        return false
    }

    override fun canStillUse(level: ServerLevel, entity: T, gameTime: Long): Boolean {
        return gameTime <= this.birthTimestamp && breedTarget != null && this.isValidBreedTarget.test(entity) && isValidBreedTarget.test(breedTarget!!)
    }

    override fun start(level: ServerLevel, entity: T, gameTime: Long) {
        BehaviorUtils.lockGazeAndWalkToEachOther(entity, breedTarget, 0.5f, 2)
        hearts(breedTarget!!)
        hearts(entity)
        val i = entity.getRandom().nextInt(50) + 275L
        this.birthTimestamp = gameTime + i
    }

    override fun tick(level: ServerLevel, owner: T, gameTime: Long) {
        if (owner.distanceToSqr(breedTarget) > 5.0) {
            return
        }

        BehaviorUtils.lockGazeAndWalkToEachOther(owner, breedTarget, 0.5f, 2)
        if (gameTime >= this.birthTimestamp) {
            breed(level, owner, breedTarget!!)
        } else if (owner.getRandom().nextInt(35) == 0) {
            hearts(breedTarget!!)
            hearts(owner)
        }
    }

    private fun hearts(villager: PathfinderMob) {
        villager.level().addNewParticles(
            ParticleTypes.HEART,
            villager.x,
            villager.y + 1.0,
            villager.z,
            0.02,
            5,
            1.0,
            villager.bbHeight.toDouble(),
        )
    }

    override fun stop(level: ServerLevel, entity: T, gameTime: Long) {
        breedTarget = null
        birthTimestamp = 0
        entity.brain.setActiveActivityIfPossible(Activity.IDLE)
    }

    private fun breed(level: ServerLevel, parent: T, partner: PathfinderMob): Optional<PathfinderMob> {
        val offspring = getBreedOffspring.apply(level, partner) ?: return Optional.empty()

        offspring.moveTo(parent.x, parent.y, parent.z, 0.0f, 0.0f)
        level.addFreshEntityWithPassengers(offspring)

        if (!offspring.isAddedToLevel) {
            return Optional.empty()
        } else {
            hearts(offspring)
            return Optional.of(offspring)
        }
    }
}
