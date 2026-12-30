package net.msrandom.witchery.entity.ai

import net.minecraft.util.Mth
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.behavior.BehaviorControl
import net.minecraft.world.entity.ai.behavior.OneShot
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder
import net.minecraft.world.entity.ai.behavior.declarative.Trigger
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.WalkTarget
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos
import net.minecraft.world.entity.ai.util.HoverRandomPos
import net.minecraft.world.entity.ai.util.LandRandomPos
import net.minecraft.world.phys.Vec3
import java.util.Optional

object FlyingRandomStrollBehavior {
    fun make(
        speedModifier: Float,
        treePosHorizontalRadius: Int = 16,
        treePosVerticalRadius: Int = 3,
        landPosHorizontalRadius: Int = 15,
        landPosVerticalRadius: Int = 15,
        hoverPosHorizontalRadius: Int = 8,
        hoverPosVerticalRadius: Int = 7,
        airPosHorizontalRadius: Int = 6,
        airPosVerticalRadius: Int = 3,
        airPosOffsetY: Int = -2,
    ): OneShot<PathfinderMob> = BehaviorBuilder.create { instance ->
        instance.group(instance.absent(MemoryModuleType.WALK_TARGET)).apply(instance) { walkTarget ->
            Trigger { _, entity, _ ->
                val position = findPosition(
                    entity,
                    treePosHorizontalRadius,
                    treePosVerticalRadius,
                    landPosHorizontalRadius,
                    landPosVerticalRadius,
                    hoverPosHorizontalRadius,
                    hoverPosVerticalRadius,
                    airPosHorizontalRadius,
                    airPosVerticalRadius,
                    airPosOffsetY,
                )

                val newWalkTarget = position?.let {
                    WalkTarget(it, speedModifier, 0)
                }

                walkTarget.setOrErase(Optional.ofNullable(newWalkTarget))

                true
            }
        }
    }

    private fun findPosition(
        entity: PathfinderMob,
        treePosHorizontalRadius: Int = 16,
        treePosVerticalRadius: Int = 3,
        landPosHorizontalRadius: Int = 15,
        landPosVerticalRadius: Int = 15,
        hoverPosHorizontalRadius: Int = 8,
        hoverPosVerticalRadius: Int = 7,
        airPosHorizontalRadius: Int = 6,
        airPosVerticalRadius: Int = 3,
        airPosOffsetY: Int = -2,
    ): Vec3? {
        var position: Vec3? = null

        if (entity.getRandom().nextFloat() >= 0.001F) {
            position = entity.level().findTreePerchPos(entity, treePosVerticalRadius, treePosHorizontalRadius)
        } else if (entity.isInWater) {
            position = LandRandomPos.getPos(entity, landPosHorizontalRadius, landPosVerticalRadius)
        }

        if (position != null) {
            return position
        }

        val view = entity.getViewVector(0.0f)

         return AirAndWaterRandomPos.getPos(
            entity,
            airPosHorizontalRadius,
            airPosVerticalRadius,
            airPosOffsetY,
            view.x,
            view.z,
            Mth.HALF_PI.toDouble(),
        )
    }
}
