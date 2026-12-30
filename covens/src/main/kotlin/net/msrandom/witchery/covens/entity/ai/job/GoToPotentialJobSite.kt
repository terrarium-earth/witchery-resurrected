package net.msrandom.witchery.covens.entity.ai.job

import com.google.common.collect.ImmutableMap
import net.minecraft.core.GlobalPos
import net.minecraft.core.Holder
import net.minecraft.network.protocol.game.DebugPackets
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.behavior.Behavior
import net.minecraft.world.entity.ai.behavior.BehaviorUtils
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.village.poi.PoiType
import net.minecraft.world.entity.schedule.Activity
import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Predicate

class GoToPotentialJobSite(private val speedModifier: Float) : Behavior<PathfinderMob>(
    ImmutableMap.of(MemoryModuleType.POTENTIAL_JOB_SITE, MemoryStatus.VALUE_PRESENT),
    TICKS_UNTIL_TIMEOUT,
) {
    override fun checkExtraStartConditions(level: ServerLevel, owner: PathfinderMob): Boolean = owner.getBrain()
        .getActiveNonCoreActivity()
        .map { it == Activity.IDLE || it == Activity.WORK }
        .orElse(true)!!

    override fun canStillUse(level: ServerLevel, entity: PathfinderMob, gameTime: Long) =
        entity.getBrain().hasMemoryValue(MemoryModuleType.POTENTIAL_JOB_SITE)

    override fun tick(level: ServerLevel, owner: PathfinderMob, gameTime: Long) = BehaviorUtils.setWalkAndLookTargetMemories(
        owner,
        (owner.getBrain().getMemory(MemoryModuleType.POTENTIAL_JOB_SITE).get()).pos(),
        this.speedModifier,
        1,
    )

    override fun stop(level: ServerLevel, entity: PathfinderMob, gameTime: Long) {
        val existingPotentialJobSite = entity.getBrain().getMemory(MemoryModuleType.POTENTIAL_JOB_SITE)

        existingPotentialJobSite.ifPresent(Consumer { site ->
            val pos = site.pos()
            val siteLevel = level.server.getLevel(site.dimension())
            if (siteLevel != null) {
                val poiManager = siteLevel.poiManager
                if (poiManager.exists(pos) { true }) {
                    poiManager.release(pos)
                }

                DebugPackets.sendPoiTicketCountPacket(level, pos)
            }
        })

        entity.getBrain().eraseMemory(MemoryModuleType.POTENTIAL_JOB_SITE)
    }

    companion object {
        private const val TICKS_UNTIL_TIMEOUT = 1200
    }
}
