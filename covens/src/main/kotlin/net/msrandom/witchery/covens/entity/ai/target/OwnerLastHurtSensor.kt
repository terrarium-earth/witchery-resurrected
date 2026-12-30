package net.msrandom.witchery.covens.entity.ai.target

import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.TamableAnimal
import net.minecraft.world.entity.ai.sensing.Sensor
import net.msrandom.witchery.covens.entity.ai.CovenWitchAi

class OwnerLastHurtSensor : Sensor<TamableAnimal>() {
    override fun requires() = setOf(CovenWitchAi.ownerLastHurtEntity)

    override fun doTick(
        level: ServerLevel,
        entity: TamableAnimal,
    ) {
        if (!entity.isTame || entity.isOrderedToSit) {
            return
        }

        val owner = entity.getOwner() ?: return

        entity.brain.setMemory(CovenWitchAi.ownerLastHurtEntity, owner.lastHurtMob)
    }
}
