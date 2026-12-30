package net.msrandom.witchery.covens.entity.ai.target

import com.google.common.collect.ImmutableMap
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.TamableAnimal
import net.minecraft.world.entity.ai.behavior.Behavior
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.targeting.TargetingConditions
import net.msrandom.witchery.covens.entity.ai.CovenWitchAi
import kotlin.jvm.optionals.getOrNull

// TODO (release) Replace with a StartAttacking condition
class OwnerHurtTarget : Behavior<TamableAnimal>(
    ImmutableMap.of(
        CovenWitchAi.ownerLastHurtEntity, MemoryStatus.VALUE_PRESENT,
        CovenWitchAi.timeOwnerLastHurt, MemoryStatus.REGISTERED,
        MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_ABSENT,
    ),
) {
    override fun checkExtraStartConditions(level: ServerLevel, entity: TamableAnimal): Boolean {
        if (!entity.isTame || entity.isOrderedToSit) {
            return false
        }

        val owner = entity.owner ?: return false

        val ownerLastHurt = entity.brain.getMemory(CovenWitchAi.ownerLastHurtEntity).get()
        val timestamp = entity.brain.getMemory(CovenWitchAi.timeOwnerLastHurt).getOrNull()

        val newTimestamp = owner.lastHurtMobTimestamp

        return newTimestamp != timestamp && canAttack(entity, ownerLastHurt) && entity.wantsToAttack(ownerLastHurt, owner)
    }

    override fun start(level: ServerLevel, entity: TamableAnimal, gameTime: Long) {
        val ownerLastHurt = entity.brain.getMemory(CovenWitchAi.ownerLastHurtEntity).get()
        entity.brain.setMemory(MemoryModuleType.ATTACK_TARGET, ownerLastHurt)

        val owner = entity.getOwner()

        if (owner != null) {
            entity.brain.setMemory(CovenWitchAi.timeOwnerLastHurt, owner.lastHurtMobTimestamp)
        }
    }

    private fun canAttack(entity: TamableAnimal, potentialTarget: LivingEntity?): Boolean {
        if (potentialTarget == null) {
            return false
        }

        if (!TargetingConditions.DEFAULT.test(entity, potentialTarget)) {
            return false
        }

        if (!entity.isWithinRestriction(potentialTarget.blockPosition())) {
            return false
        }

        return true
    }
}
