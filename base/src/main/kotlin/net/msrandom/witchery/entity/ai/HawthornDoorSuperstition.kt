package net.msrandom.witchery.entity.ai

import net.minecraft.core.BlockPos
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.Mob
import net.minecraft.world.entity.ai.behavior.OneShot
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder
import net.minecraft.world.entity.ai.behavior.declarative.Trigger
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.npc.Villager
import net.minecraft.world.entity.schedule.Activity
import net.minecraft.world.level.pathfinder.Path
import net.minecraft.world.phys.Vec3
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.WitcheryResurrected
import net.msrandom.witchery.init.WitcheryBlocks
import net.msrandom.witchery.util.getValue
import net.msrandom.witchery.util.minus
import net.msrandom.witchery.util.times
import java.util.*
import kotlin.jvm.optionals.getOrNull

object HawthornDoorSuperstition {
    const val PATHING_COOLDOWN = 2400L

    val memoryModuleRegistrar = ContentRegistrar(Registries.MEMORY_MODULE_TYPE, WitcheryResurrected.MOD_ID)

    val walkTargetHawthornDoor by memoryModuleRegistrar.register("walk_target_hawthorn_door") {
        MemoryModuleType<BlockPos>(Optional.empty())
    }

    val hawthornDoorToAvoid by memoryModuleRegistrar.register("hawthorn_door_to_avoid") {
        MemoryModuleType<BlockPos>(Optional.empty())
    }

    fun isAvoidingPos(mob: Mob?, x: Int, y: Int, z: Int): Boolean {
        if (mob !is Villager) {
            return false
        }

        val door = mob.brain.getMemory(hawthornDoorToAvoid).getOrNull() ?: return false

        return door.distToCenterSqr(x + 0.5, y + 0.5, z + 0.5) < 4
    }

    fun onSetNavigationPath(level: ServerLevel, mob: Mob, path: Path?) {
        if (mob !is Villager) {
            return
        }

        val hawthornDoorPos = path?.let {
            (0 until it.nodeCount).firstNotNullOfOrNull { index ->
                val pos = it.getNodePos(index)

                if (level.getBlockState(pos).`is`(WitcheryBlocks.hawthornDoor)) {
                    pos
                } else {
                    null
                }
            }
        }

        mob.brain.setMemory(walkTargetHawthornDoor, hawthornDoorPos)
    }

    private fun avoidHawthornDoor(mob: Villager, door: BlockPos) {
        mob.setUnhappy()
        mob.navigation.stop()

        val awayVector = mob.position() - door.center
        val awayMotion = Vec3(awayVector.x, 0.0, awayVector.z).normalize() * 0.1

        mob.setDeltaMovement(awayMotion.x(), mob.deltaMovement.y(), awayMotion.z())
    }

    fun avoidHawthornDoors(): OneShot<Villager> = BehaviorBuilder.create { instance ->
        instance.group(
            instance.present(walkTargetHawthornDoor),
            instance.registered(hawthornDoorToAvoid),
            instance.present(MemoryModuleType.PATH),
            instance.present(MemoryModuleType.WALK_TARGET),
        ).apply(instance) { doorPositionAccessor, avoidPosAccessor, pathAccessor, walkTargetAccessor ->
            Trigger { _, entity, _ ->
                val doorPosition = instance.get(doorPositionAccessor)

                if (!doorPosition.closerToCenterThan(entity.position(), 2.5)) {
                    return@Trigger false
                }

                val topDoorPosition = doorPosition.above()

                avoidPosAccessor.setWithExpiry(doorPosition, PATHING_COOLDOWN)
                doorPositionAccessor.erase()
                pathAccessor.erase()
                walkTargetAccessor.erase()

                avoidHawthornDoor(entity, topDoorPosition)

                true
            }
        }
    }
}
