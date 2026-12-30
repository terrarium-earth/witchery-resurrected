package net.msrandom.witchery.covens.entity.ai.target

import com.google.common.collect.ImmutableMap
import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Mth
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.behavior.Behavior
import net.minecraft.world.entity.ai.behavior.BehaviorUtils
import net.minecraft.world.entity.ai.behavior.EntityTracker
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.monster.RangedAttackMob
import kotlin.math.sqrt

class RangedAttack<E>(
    private val attackIntervalMin: Int = 60,
    private val attackIntervalMax: Int = 60,
    private val attackRadius: Float = 10f,
) : Behavior<E>(
    ImmutableMap.of(
        MemoryModuleType.LOOK_TARGET,
        MemoryStatus.REGISTERED,
        MemoryModuleType.ATTACK_TARGET,
        MemoryStatus.VALUE_PRESENT
    ), TIMEOUT
) where E : Mob, E : RangedAttackMob {
    private var attackTime = -1

    override fun checkExtraStartConditions(level: ServerLevel, owner: E): Boolean {
        val target = getAttackTarget(owner)
        return BehaviorUtils.canSee(owner, target) && owner.distanceToSqr(target) < attackRadius * attackRadius
    }

    override fun canStillUse(level: ServerLevel, entity: E, gameTime: Long): Boolean {
        return entity.getBrain().hasMemoryValue(MemoryModuleType.ATTACK_TARGET) && this.checkExtraStartConditions(level, entity)
    }

    override fun stop(level: ServerLevel, entity: E, gameTime: Long) {
        super.stop(level, entity, gameTime)
        attackTime = -1
    }

    override fun tick(level: ServerLevel, owner: E, gameTime: Long) {
        val target: LivingEntity = getAttackTarget(owner)
        this.lookAtTarget(owner, target)
        this.performAttack(owner, target)
    }

    private fun performAttack(shooter: E, target: LivingEntity) {
        val distanceSqr: Double = shooter.distanceToSqr(target.x, target.y, target.z)

        if (--this.attackTime == 0) {
            val velocity: Float = sqrt(distanceSqr).toFloat() / this.attackRadius
            shooter.performRangedAttack(target, Mth.clamp(velocity, 0.1f, 1.0f))
            this.attackTime = Mth.floor(velocity * (this.attackIntervalMax - this.attackIntervalMin).toFloat() + this.attackIntervalMin.toFloat())
        } else if (this.attackTime < 0) {
            this.attackTime = Mth.floor(
                Mth.lerp(
                    sqrt(distanceSqr) / this.attackRadius.toDouble(),
                    this.attackIntervalMin.toDouble(),
                    this.attackIntervalMax.toDouble(),
                )
            )
        }
    }

    private fun lookAtTarget(shooter: Mob, target: LivingEntity) {
        shooter.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, EntityTracker(target, true))
    }

    companion object {
        private const val TIMEOUT = 1200

        private fun getAttackTarget(shooter: LivingEntity) =
            shooter.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).get()
    }
}
