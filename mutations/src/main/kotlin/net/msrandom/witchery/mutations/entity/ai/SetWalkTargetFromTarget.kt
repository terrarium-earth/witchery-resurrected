package net.msrandom.witchery.mutations.entity.ai

import net.minecraft.core.BlockPos
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.behavior.OneShot
import net.minecraft.world.entity.ai.behavior.PositionTracker
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder
import net.minecraft.world.entity.ai.behavior.declarative.Trigger
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.WalkTarget
import net.minecraft.world.phys.Vec3
import kotlin.jvm.optionals.getOrDefault
import kotlin.math.max
import kotlin.math.roundToInt

object SetWalkTargetFromTarget {
    fun <T : LivingEntity> makeDeliveryTarget(speedModifier: Float, stop: (T) -> Unit): OneShot<T> = BehaviorBuilder.create { instance ->
        instance.group(
            instance.present(MutationMemoryModules.deliveryTarget),
            instance.absent(MutationMemoryModules.pickupTarget),
            instance.registered(MemoryModuleType.WALK_TARGET),
        ).apply(instance) { deliveryTarget, pickupTarget, walkTarget ->
            Trigger { level, entity, _ ->
                val target = instance.get(deliveryTarget).getPosition(level)

                if (target == null) {
                    stop(entity)
                    deliveryTarget.erase()
                    pickupTarget.erase()

                    return@Trigger true
                }

                walkTarget.set(WalkTarget(target, speedModifier, entity.firstPassenger?.let { max(it.bbHeight, it.bbWidth).roundToInt() + 1 } ?: 2))

                true
            }
        }
    }

    fun <T : LivingEntity> makePickupTarget(speedModifier: Float, cancelAfterTicks: Long, distToPickup: Double, stop: (T) -> Unit): OneShot<T> = BehaviorBuilder.create { instance ->
        instance.group(
            instance.present(MutationMemoryModules.deliveryTarget),
            instance.present(MutationMemoryModules.pickupTarget),
            instance.registered(MemoryModuleType.WALK_TARGET),
            instance.registered(MutationMemoryModules.cantReachPickTargetSince),
        ).apply(instance) { deliveryTarget, pickupTarget, walkTarget, cantReachPickTargetSince ->
            Trigger { level, entity, time ->
                val target = level.getEntity(instance.get(pickupTarget).id)

                if (target == null) {
                    stop(entity)
                    deliveryTarget.erase()
                    pickupTarget.erase()
                    cantReachPickTargetSince.erase()
                } else if (target.boundingBox.inflate(distToPickup).contains(entity.position())) {
                    if (target.startRiding(entity)) {
                        pickupTarget.erase()
                    } else if (instance.tryGet(cantReachPickTargetSince).isEmpty) {
                        cantReachPickTargetSince.set(time)
                    } else if (time - instance.tryGet(cantReachPickTargetSince).getOrDefault(0) > cancelAfterTicks) {
                        stop(entity)
                        deliveryTarget.erase()
                        pickupTarget.erase()
                        cantReachPickTargetSince.erase()
                    }
                } else {
                    walkTarget.set(WalkTarget(OffsetEntityTracker(target, Vec3(0.0, target.bbHeight + 0.25, 0.0)), speedModifier, 2))
                }

                true
            }
        }
    }

    private data class OffsetEntityTracker(val entity: Entity, val offset: Vec3) : PositionTracker {

        override fun currentPosition(): Vec3 = this.entity.position().add(this.offset)
        override fun currentBlockPosition(): BlockPos = this.entity.blockPosition().offset(this.offset.x.roundToInt(), this.offset.y.roundToInt(), this.offset.z.roundToInt())
        override fun isVisibleBy(entity: LivingEntity): Boolean = true
    }
}
