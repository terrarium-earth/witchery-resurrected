package net.msrandom.witchery.covens.entity.ai.job

import net.minecraft.core.BlockPos
import net.minecraft.core.GlobalPos
import net.minecraft.core.Holder
import net.minecraft.network.protocol.game.DebugPackets
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.behavior.BehaviorControl
import net.minecraft.world.entity.ai.behavior.BehaviorUtils
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder
import net.minecraft.world.entity.ai.behavior.declarative.Trigger
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.village.poi.PoiType
import net.msrandom.witchery.covens.entity.EntityCovenWitch

object YieldJobSite {
    fun create(speedModifier: Float): BehaviorControl<PathfinderMob> = BehaviorBuilder.create {
        it.group(
            it.present(MemoryModuleType.POTENTIAL_JOB_SITE),
            it.absent(MemoryModuleType.JOB_SITE),
            it.present(MemoryModuleType.NEAREST_LIVING_ENTITIES),
            it.registered(MemoryModuleType.WALK_TARGET),
            it.registered(MemoryModuleType.LOOK_TARGET)
        )
            .apply(it) { potentialJobSite, _, nearestLivingEntities, walkTarget, lookTarget ->
                Trigger { level, entity: PathfinderMob, _ ->
                    val pos = it.get(potentialJobSite).pos()
                    val poiType = level.poiManager.getType(pos)

                    poiType.flatMap { poiTypeHolder ->
                        it.get(nearestLivingEntities)
                            .stream()
                            .filter { nearEntity -> nearEntity is EntityCovenWitch && nearEntity !== entity }
                            .filter { it.isAlive }
                            .filter { nearWitch: LivingEntity ->
                                nearbyWantsJobsite(
                                    poiTypeHolder,
                                    nearWitch as EntityCovenWitch,
                                    pos
                                )
                            }
                            .findFirst()
                    }.ifPresent { nearWitch ->
                        walkTarget.erase()
                        lookTarget.erase()
                        potentialJobSite.erase()
                        if (nearWitch.getBrain().getMemory(MemoryModuleType.JOB_SITE).isEmpty) {
                            BehaviorUtils.setWalkAndLookTargetMemories(nearWitch, pos, speedModifier, 1)
                            nearWitch.getBrain().setMemory(
                                MemoryModuleType.POTENTIAL_JOB_SITE,
                                GlobalPos.of(level.dimension(), pos)
                            )
                            DebugPackets.sendPoiTicketCountPacket(level, pos)
                        }
                    }
                    true
                }
            }
    }

    private fun nearbyWantsJobsite(poi: Holder<PoiType>, witch: EntityCovenWitch, pos: BlockPos): Boolean {
        val hasPotentialJobSite = witch.getBrain().getMemory(MemoryModuleType.POTENTIAL_JOB_SITE).isPresent

        if (hasPotentialJobSite) {
            return false
        }

        val site = witch.getBrain().getMemory(MemoryModuleType.JOB_SITE)
        return site.map { it.pos() == pos }.orElseGet{ canReachPos(witch, pos, poi.value()) }
    }

    private fun canReachPos(mob: PathfinderMob, pos: BlockPos, poi: PoiType) =
        mob.getNavigation().createPath(pos, poi.validRange())?.canReach() == true
}
