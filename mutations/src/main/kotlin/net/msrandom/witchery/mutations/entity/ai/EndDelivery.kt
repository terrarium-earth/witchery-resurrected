package net.msrandom.witchery.mutations.entity.ai

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.behavior.OneShot
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder
import net.minecraft.world.entity.ai.behavior.declarative.Trigger
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.level.pathfinder.Path

object EndDelivery {
    fun <E : LivingEntity> make(stop: (E) -> Unit): OneShot<E> = BehaviorBuilder.create { instance ->
        instance.group(
            instance.registered(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE),
            instance.registered(MemoryModuleType.WALK_TARGET),
            instance.registered(MemoryModuleType.PATH),
            instance.present(MutationMemoryModules.deliveryTarget),
        ).apply(instance) { cantReachWalkTargetSince, walkTarget, path, deliveryTarget ->
            Trigger { _, monkey, _ ->
                if (monkey.brain.getMemoryInternal(MutationMemoryModules.pickupTarget)?.isPresent == true) {
                    return@Trigger false
                }


                val walkTarget = instance.tryGet(walkTarget)

                val pathDone = walkTarget.isEmpty || instance
                    .tryGet(path)
                    .map(Path::isDone)
                    .orElse(true)!!

                if (!pathDone && !instance.tryGet(cantReachWalkTargetSince).isPresent) {
                    return@Trigger false
                }

                if (walkTarget.isPresent) {
                    val target = walkTarget.get()

                    if (target.target.currentBlockPosition().distManhattan(monkey.blockPosition()) > target.closeEnoughDist) {
                        return@Trigger false
                    }
                }

                stop(monkey)
                deliveryTarget.erase()

                true
            }
        }
    }
}
