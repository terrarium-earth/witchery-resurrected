package net.msrandom.witchery.mutations.entity.ai

import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.sensing.NearestVisibleLivingEntitySensor
import net.minecraft.world.entity.monster.Phantom

class OwlAttackablesSensor : NearestVisibleLivingEntitySensor() {
    override fun isMatchingEntity(attacker: LivingEntity, target: LivingEntity): Boolean {
        return isEntityAttackable(attacker, target) && target is Phantom
    }

    override fun getMemory(): MemoryModuleType<LivingEntity?> {
        return MemoryModuleType.NEAREST_ATTACKABLE
    }

    companion object {
        const val TARGET_DETECTION_DISTANCE: Float = 10.0f
    }
}
