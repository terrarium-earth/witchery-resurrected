package net.msrandom.witchery.mutations.entity.ai

import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.TamableAnimal
import net.minecraft.world.entity.ai.behavior.Behavior
import net.minecraft.world.entity.ai.behavior.EntityTracker
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.memory.WalkTarget
import net.minecraft.world.level.pathfinder.PathType
import java.util.*

class FollowOwner(
    private val speedModifier: Double,
    private val startDistance: Float,
    private val stopDistance: Float,
) : Behavior<TamableAnimal>(
    mapOf(
        MemoryModuleType.WALK_TARGET to MemoryStatus.VALUE_ABSENT,
        MemoryModuleType.LOOK_TARGET to MemoryStatus.REGISTERED,
    )
) {
    private var owner: LivingEntity? = null
    private var timeToRecalcPath = 0
    private var oldWaterCost = 0f

    override fun checkExtraStartConditions(level: ServerLevel, tamable: TamableAnimal): Boolean {
        val owner = tamable.owner

        if (owner == null) {
            return false
        } else if (tamable.unableToMoveToOwner()) {
            return false
        } else if (tamable.distanceToSqr(owner) < (this.startDistance * this.startDistance).toDouble()) {
            return false
        } else {
            return true
        }
    }

    override fun canStillUse(level: ServerLevel, entity: TamableAnimal, gameTime: Long): Boolean {
        return owner != null && !entity.navigation.isDone && !entity.unableToMoveToOwner() && entity.distanceToSqr(this.owner) > (this.stopDistance * this.stopDistance).toDouble()
    }

    override fun start(level: ServerLevel, entity: TamableAnimal, gameTime: Long) {
        this.owner = entity.owner
        this.timeToRecalcPath = 0
        this.oldWaterCost = entity.getPathfindingMalus(PathType.WATER)
        entity.setPathfindingMalus(PathType.WATER, 0.0f)
        entity.brain.setMemory(MemoryModuleType.WALK_TARGET, WalkTarget(owner, speedModifier.toFloat(), 2))
        entity.brain.setMemory(MemoryModuleType.LOOK_TARGET, EntityTracker(owner, false))
    }

    override fun stop(level: ServerLevel, entity: TamableAnimal, gameTime: Long) {
        this.owner = null
        entity.setPathfindingMalus(PathType.WATER, this.oldWaterCost)
        entity.brain.eraseMemory(MemoryModuleType.WALK_TARGET)
        entity.brain.eraseMemory(MemoryModuleType.LOOK_TARGET)
    }

    override fun tick(level: ServerLevel, tamable: TamableAnimal, gameTime: Long) {
        super.tick(level, tamable, gameTime)

        val shouldTeleport = tamable.shouldTryTeleportToOwner()

        if (--this.timeToRecalcPath <= 0) {
            this.timeToRecalcPath = 5

            if (shouldTeleport) {
                tamable.tryToTeleportToOwner()
            }
        }
    }
}
