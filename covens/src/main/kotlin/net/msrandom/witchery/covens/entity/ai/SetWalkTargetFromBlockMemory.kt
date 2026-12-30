package net.msrandom.witchery.covens.entity.ai

import net.minecraft.core.BlockPos
import net.minecraft.core.GlobalPos
import net.minecraft.world.entity.ai.behavior.OneShot
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder
import net.minecraft.world.entity.ai.behavior.declarative.Trigger
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.WalkTarget
import net.minecraft.world.entity.ai.util.DefaultRandomPos
import net.minecraft.world.phys.Vec3
import net.msrandom.witchery.covens.entity.EntityCovenWitch
import java.util.function.Function

object SetWalkTargetFromBlockMemory {
    fun create(
        blockTargetMemory: MemoryModuleType<GlobalPos>,
        speedModifier: Float,
        closeEnoughDist: Int,
        tooFarDistance: Int,
        tooLongUnreachableDuration: Int,
    ): OneShot<EntityCovenWitch> = BehaviorBuilder.create(
        Function {
            it.group(
                it.registered(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE),
                it.absent(MemoryModuleType.WALK_TARGET),
                it.present(blockTargetMemory),
            )
                .apply(
                    it
                ) { cantReachWalkTargetSince, walkTarget, blockTarget ->
                    Trigger { level, witch, gameTime: Long ->
                        val blockTargetValue = it.get(blockTarget)
                        val cantReachWalkTargetSinceValue = it.tryGet(cantReachWalkTargetSince)

                        if (blockTargetValue.dimension() !== level.dimension() || !(cantReachWalkTargetSinceValue.isEmpty ||
                                    level.gameTime - cantReachWalkTargetSinceValue.get() <= tooLongUnreachableDuration.toLong())
                        ) {
                            witch.releasePoi(blockTargetMemory)
                            blockTarget!!.erase()
                            cantReachWalkTargetSince!!.set(gameTime)
                            return@Trigger true
                        }

                        if (blockTargetValue.pos().distManhattan(witch!!.blockPosition()) <= tooFarDistance) {
                            if (blockTargetValue.pos().distManhattan(witch.blockPosition()) > closeEnoughDist) {
                                walkTarget!!.set(
                                    WalkTarget(
                                        blockTargetValue.pos(),
                                        speedModifier,
                                        closeEnoughDist
                                    )
                                )
                            }

                            return@Trigger true
                        }

                        var newTarget: Vec3? = null
                        var checked = 0
                        val limit = 1000

                        while (newTarget == null ||
                            BlockPos.containing(newTarget).distManhattan(witch.blockPosition()) >
                            tooFarDistance
                        ) {
                            newTarget = DefaultRandomPos.getPosTowards(
                                witch,
                                15,
                                7,
                                Vec3.atBottomCenterOf(blockTargetValue.pos()),
                                Math.PI / 2,
                            )

                            if (++checked == limit) {
                                witch.releasePoi(blockTargetMemory)
                                blockTarget!!.erase()
                                cantReachWalkTargetSince!!.set(gameTime)
                                return@Trigger true
                            }
                        }

                        walkTarget.set(WalkTarget(newTarget, speedModifier, closeEnoughDist))
                        true
                    }
                }
        }
    )
}
