package net.msrandom.witchery.mutations.entity.ai

import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.tags.DamageTypeTags
import net.minecraft.tags.FluidTags
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.ai.behavior.Behavior
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.memory.WalkTarget
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos
import net.minecraft.world.level.BlockGetter
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.entity.TameableFlyingMob
import java.util.*
import java.util.function.Predicate

class TameablePanic<E : TameableFlyingMob>(private val speedMultiplier: Float) : Behavior<E>(
    mapOf(
        MemoryModuleType.IS_PANICKING to MemoryStatus.REGISTERED,
        MemoryModuleType.HURT_BY to MemoryStatus.REGISTERED,
    ),
    100,
    120,
) {
    override fun checkExtraStartConditions(level: ServerLevel, owner: E): Boolean {
        val panicCause = owner.getBrain().getMemory(MemoryModuleType.HURT_BY)
            .map { source -> source.`is`(DamageTypeTags.PANIC_CAUSES) }
            .orElse(false)!!

        return panicCause || owner.getBrain().hasMemoryValue(MemoryModuleType.IS_PANICKING)
    }

    override fun canStillUse(level: ServerLevel, entity: E, gameTime: Long): Boolean {
        return true
    }

    override fun start(level: ServerLevel, entity: E, gameTime: Long) {
        entity.getBrain().setMemory(MemoryModuleType.IS_PANICKING, true)
        entity.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET)
    }

    override fun stop(level: ServerLevel, entity: E, gameTime: Long) {
        entity.brain.eraseMemory(MemoryModuleType.IS_PANICKING)
    }

    override fun tick(level: ServerLevel, owner: E, gameTime: Long) {
        if (!owner.unableToMoveToOwner() && owner.shouldTryTeleportToOwner()) {
            owner.tryToTeleportToOwner()
            owner.navigation.stop()
        } else if (owner.getNavigation().isDone) {
            val pos = this.getPanicPos(owner, level)
            if (pos != null) {
                owner.getBrain().setMemory(MemoryModuleType.WALK_TARGET, WalkTarget(pos, this.speedMultiplier, 0))
            }
        }
    }

    private fun getPanicPos(pathfinder: E?, level: ServerLevel): Vec3? {
        if (pathfinder!!.isOnFire) {
            val waterPos = this.lookForWater(level, pathfinder).map(Vec3::atBottomCenterOf)

            if (waterPos.isPresent) {
                return waterPos.get()
            }
        }

        val view = pathfinder.getViewVector(0.0f)

        return AirAndWaterRandomPos.getPos(
            pathfinder,
            9,
            3,
            2,
            view.x,
            view.z,
            Mth.HALF_PI.toDouble()
        )
    }

    private fun lookForWater(level: BlockGetter, entity: Entity): Optional<BlockPos> {
        val pos = entity.blockPosition()

        if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty) {
            return Optional.empty<BlockPos>()
        }

        val predicate: Predicate<BlockPos> = if (Mth.ceil(entity.bbWidth) == 2) {
            Predicate { pos ->
                BlockPos.squareOutSouthEast(pos).allMatch { pos ->
                    level.getFluidState(pos).`is`(FluidTags.WATER)
                }
            }
        } else {
            Predicate { pos -> level.getFluidState(pos).`is`(FluidTags.WATER) }
        }

        return BlockPos.findClosestMatch(pos, 5, 1, predicate)
    }
}
