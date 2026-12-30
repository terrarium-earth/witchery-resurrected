package net.msrandom.witchery.covens.entity.ai

import com.mojang.datafixers.kinds.Const
import com.mojang.datafixers.util.Unit
import net.minecraft.core.BlockPos
import net.minecraft.core.SectionPos
import net.minecraft.server.level.ServerLevel
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.behavior.BehaviorControl
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder
import net.minecraft.world.entity.ai.behavior.declarative.MemoryAccessor
import net.minecraft.world.entity.ai.behavior.declarative.Trigger
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.WalkTarget
import net.minecraft.world.entity.ai.util.LandRandomPos
import net.minecraft.world.phys.Vec3
import java.util.function.Function
import java.util.function.ToDoubleFunction

object GoToClosestVillage {
    fun create(speedModifier: Float, closeEnoughDist: Int) = BehaviorBuilder.create {
        it.group(it.absent(MemoryModuleType.WALK_TARGET)).apply(it) { walkTarget ->
            Trigger { level, mob: PathfinderMob, _ ->
                if (level!!.isVillage(mob.blockPosition())) {
                    return@Trigger false
                }

                val poiManager = level.poiManager
                val sectionsToVillage = poiManager.sectionsToVillage(SectionPos.of(mob.blockPosition()))
                var villagePosition: Vec3? = null

                for (i in 0 until 5) {
                    val potentialPosition = LandRandomPos.getPos(
                        mob,
                        15,
                        7
                    ) {
                        (-poiManager.sectionsToVillage(SectionPos.of(it))).toDouble()
                    }

                    if (potentialPosition != null) {
                        val newSectionsToVillage = poiManager.sectionsToVillage(
                            SectionPos.of(
                                BlockPos.containing(potentialPosition)
                            )
                        )
                        if (newSectionsToVillage < sectionsToVillage) {
                            villagePosition = potentialPosition
                            break
                        }

                        if (newSectionsToVillage == sectionsToVillage) {
                            villagePosition = potentialPosition
                        }
                    }
                }

                if (villagePosition != null) {
                    walkTarget.set(WalkTarget(villagePosition, speedModifier, closeEnoughDist))
                }

                return@Trigger true
            }
        }
    }
}
