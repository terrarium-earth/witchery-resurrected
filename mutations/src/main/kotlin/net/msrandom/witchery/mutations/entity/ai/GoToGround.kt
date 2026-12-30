package net.msrandom.witchery.mutations.entity.ai

import net.minecraft.core.BlockPos
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.behavior.OneShot
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder
import net.minecraft.world.entity.ai.behavior.declarative.Trigger
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.WalkTarget
import net.minecraft.world.entity.ai.util.LandRandomPos
import net.minecraft.world.level.levelgen.Heightmap
import net.msrandom.witchery.entity.TameableFlyingMob

object GoToGround {
    fun make(speedModifier: Float): OneShot<TameableFlyingMob> = BehaviorBuilder.create {
        it.group(
            it.absent(MemoryModuleType.WALK_TARGET),
            it.present(MutationMemoryModules.orderedToSit),
        ).apply(it) { walkTarget, _ ->
            Trigger { level, entity, _ ->
                if (!entity.isFlying) {
                    return@Trigger false
                }

                val pos = if (entity.isInWaterOrBubble) {
                    LandRandomPos.getPos(entity, 15, 7)?.let(BlockPos::containing)
                } else {
                    level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, entity.blockPosition())
                }

                if (pos != null) {
                    walkTarget.set(WalkTarget(pos, speedModifier, 0))
                    true
                } else {
                    false
                }
            }
        }
    }
}
