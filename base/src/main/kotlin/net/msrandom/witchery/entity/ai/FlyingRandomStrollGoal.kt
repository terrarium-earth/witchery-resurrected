package net.msrandom.witchery.entity.ai

import net.minecraft.util.Mth
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos
import net.minecraft.world.entity.ai.util.HoverRandomPos
import net.minecraft.world.phys.Vec3

class FlyingRandomStrollGoal(
    mob: PathfinderMob,
    speedModifier: Double,
    private val hoverPosHorizontalRadius: Int = 8,
    private val hoverPosVerticalRadius: Int = 7,
    private val airPosHorizontalRadius: Int = 6,
    private val airPosVerticalRadius: Int = 3,
    private val airPosOffsetY: Int = -1,
) : WaterAvoidingRandomStrollGoal(mob, speedModifier) {
    override fun getPosition(): Vec3? {
        val view = this.mob.getViewVector(0.0f)

        val hoverPos = HoverRandomPos.getPos(
            this.mob,
            hoverPosHorizontalRadius,
            hoverPosVerticalRadius,
            view.x,
            view.z,
            Mth.HALF_PI,
            3,
            1,
        )

        return hoverPos ?: AirAndWaterRandomPos.getPos(
            this.mob,
            airPosHorizontalRadius,
            airPosVerticalRadius,
            airPosOffsetY,
            view.x,
            view.z,
            Mth.HALF_PI.toDouble(),
        )
    }
}
