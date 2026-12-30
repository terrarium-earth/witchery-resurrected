package net.msrandom.witchery.mutations.entity.ai

import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.TamableAnimal
import net.minecraft.world.entity.ai.behavior.Behavior
import net.minecraft.world.entity.ai.goal.Goal
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.msrandom.witchery.entity.TameableFlyingMob
import java.util.*

object SitWhenOrderedTo : Behavior<TameableFlyingMob>(
    mapOf(MutationMemoryModules.orderedToSit to MemoryStatus.VALUE_PRESENT),
    Int.MAX_VALUE,
    Int.MIN_VALUE,
) {
    override fun canStillUse(level: ServerLevel, entity: TameableFlyingMob, gameTime: Long) =
        entity.brain.checkMemory(MutationMemoryModules.orderedToSit, MemoryStatus.VALUE_PRESENT)

    override fun checkExtraStartConditions(level: ServerLevel, owner: TameableFlyingMob): Boolean {
        return owner.isTame && !owner.isFlying && !owner.isInWaterOrBubble
    }

    override fun start(level: ServerLevel, entity: TameableFlyingMob, gameTime: Long) {
        super.start(level, entity, gameTime)
        entity.navigation.stop()
        entity.isInSittingPose = true
    }

    override fun stop(level: ServerLevel, entity: TameableFlyingMob, gameTime: Long) {
        super.stop(level, entity, gameTime)
        entity.isInSittingPose = false
    }
}
