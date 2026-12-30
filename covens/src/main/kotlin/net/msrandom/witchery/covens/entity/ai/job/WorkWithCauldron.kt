package net.msrandom.witchery.covens.entity.ai.job

import com.google.common.collect.ImmutableMap
import net.minecraft.core.BlockPos
import net.minecraft.core.GlobalPos
import net.minecraft.core.particles.ParticleTypes
import net.minecraft.server.level.ServerLevel
import net.minecraft.sounds.SoundEvents
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.behavior.Behavior
import net.minecraft.world.entity.ai.behavior.BlockPosTracker
import net.minecraft.world.entity.ai.behavior.PositionTracker
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.level.material.Fluids
import net.msrandom.witchery.covens.entity.EntityCovenWitch
import net.msrandom.witchery.init.WitcheryTileEntities
import net.msrandom.witchery.util.addNewParticles
import net.msrandom.witchery.util.randomPitch
import net.neoforged.neoforge.capabilities.Capabilities
import net.neoforged.neoforge.fluids.FluidStack
import net.neoforged.neoforge.fluids.capability.IFluidHandler
import java.util.function.Consumer

class WorkWithCauldron : Behavior<EntityCovenWitch>(
    ImmutableMap.of(
        MemoryModuleType.JOB_SITE, MemoryStatus.VALUE_PRESENT, MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED
    )
) {
    private var lastCheck: Long = 0

    override fun checkExtraStartConditions(level: ServerLevel, owner: EntityCovenWitch): Boolean {
        if (level.getGameTime() - this.lastCheck < CHECK_COOLDOWN) {
            return false
        } else if (level.random.nextInt(2) != 0) {
            return false
        } else {
            this.lastCheck = level.gameTime
            val pos = owner.getBrain().getMemory(MemoryModuleType.JOB_SITE).get()
            return pos.dimension() === level.dimension() && pos.pos().closerToCenterThan(owner.position(), DISTANCE)
        }
    }

    override fun start(level: ServerLevel, entity: EntityCovenWitch, gameTime: Long) {
        val brain = entity.getBrain()
        brain.setMemory(MemoryModuleType.LAST_WORKED_AT_POI, gameTime)
        brain.getMemory(MemoryModuleType.JOB_SITE).ifPresent(Consumer { global: GlobalPos? ->
            brain.setMemory(MemoryModuleType.LOOK_TARGET, BlockPosTracker(global!!.pos()))
            useWorkstation(level, entity, global.pos())
        })
    }

    private fun useWorkstation(level: ServerLevel, villager: EntityCovenWitch, pos: BlockPos) {
        villager.makeSound(SoundEvents.BREWING_STAND_BREW)
        level.addNewParticles(ParticleTypes.INSTANT_EFFECT, pos.x + 0.5, pos.y + 1.0, pos.z + 0.5)

        val fluidCapability = level.getCapability(Capabilities.FluidHandler.BLOCK, pos, villager.direction.opposite) ?: return

        val toFill = FluidStack(Fluids.WATER, fluidCapability.getTankCapacity(0))
        fluidCapability.fill(toFill, IFluidHandler.FluidAction.EXECUTE)
    }

    override fun canStillUse(level: ServerLevel, entity: EntityCovenWitch, gameTime: Long): Boolean {
        val jobSite = entity.getBrain().getMemory(MemoryModuleType.JOB_SITE)
        if (jobSite.isEmpty) {
            return false
        } else {
            val pos = jobSite.get()
            return pos.dimension() === level.dimension() && pos.pos().closerToCenterThan(entity.position(), DISTANCE)
        }
    }

    companion object {
        private const val CHECK_COOLDOWN = 300
        private const val DISTANCE = 1.73
    }
}
