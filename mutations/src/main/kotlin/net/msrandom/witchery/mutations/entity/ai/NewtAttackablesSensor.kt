package net.msrandom.witchery.mutations.entity.ai

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.sensing.NearestVisibleLivingEntitySensor
import net.minecraft.world.entity.animal.frog.Frog
import net.minecraft.world.entity.animal.frog.Tadpole
import net.msrandom.witchery.mutations.entity.Newt

private const val TARGET_DETECTION_DISTANCE = 64.0

class NewtAttackablesSensor : NearestVisibleLivingEntitySensor() {
    override fun isMatchingEntity(attacker: LivingEntity, target: LivingEntity): Boolean {
        if (target.distanceToSqr(attacker) > TARGET_DETECTION_DISTANCE) return false
        if (!isEntityAttackable(attacker, target)) return false
        if (attacker.getBrain().hasMemoryValue(MemoryModuleType.HAS_HUNTING_COOLDOWN)) return false
        if (attacker is Newt && !attacker.canFallInLove()) return false

        if (target is Newt) {
            return target.isBaby
        }

        return target is Frog || target is Tadpole
    }

    override fun getMemory(): MemoryModuleType<LivingEntity?> = MemoryModuleType.NEAREST_ATTACKABLE
}