package net.msrandom.witchery.mutations.entity.ai

import net.minecraft.server.level.ServerLevel
import net.minecraft.util.Unit
import net.minecraft.world.entity.TamableAnimal
import net.minecraft.world.entity.ai.sensing.Sensor

class OrderedToSitSensor : Sensor<TamableAnimal>() {
    override fun doTick(level: ServerLevel, entity: TamableAnimal) {
        if (entity.isOrderedToSit) {
            entity.brain.setMemory(MutationMemoryModules.orderedToSit, Unit.INSTANCE)
        } else {
            entity.brain.eraseMemory(MutationMemoryModules.orderedToSit)
        }
    }

    override fun requires() = setOf(MutationMemoryModules.orderedToSit)
}
