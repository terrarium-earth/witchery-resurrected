package net.msrandom.witchery.vampires.entity

import net.msrandom.witchery.vampires.WitcheryVampires
import net.minecraft.world.effect.MobEffectInstance
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.behavior.EntityTracker
import net.minecraft.world.entity.ai.behavior.OneShot
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder
import net.minecraft.world.entity.ai.behavior.declarative.Trigger
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.WalkTarget
import net.minecraft.world.entity.schedule.Activity
import net.msrandom.witchery.vampires.potion.TransformationPotions
import java.util.function.Function

object MesmerizedFollowVampire {
    fun create(): OneShot<PathfinderMob> {
        val minDistance = 8
        val maxDistance = 16
        val speed = 0.8f

        return BehaviorBuilder.create(
            Function { instance: BehaviorBuilder.Instance<PathfinderMob> ->
                instance.group(
                    instance.present(WitcheryVampires.mesmerizerMemory),
                    instance.registered(MemoryModuleType.LOOK_TARGET),
                    instance.registered(MemoryModuleType.WALK_TARGET),
                ).apply(instance) { mesmerizer, lookTarget, walkTarget ->
                    Trigger { level, mob, gameTime ->
                        val effect = mob.getEffect(TransformationPotions.mesmerized)

                        if (effect == null) {
                            mob.brain.eraseMemory(WitcheryVampires.mesmerizerMemory)
                            mob.brain.setDefaultActivity(Activity.IDLE)
                            mob.brain.updateActivityFromSchedule(mob.level().dayTime, gameTime)

                            return@Trigger true
                        }

                        val mesmerizerId = instance.get(mesmerizer)
                        val mesmerizer = level.getEntity(mesmerizerId)

                        if (mob.closerThan(mesmerizer, maxDistance + 1.0)) {
                            if (!mob.closerThan(mesmerizer, minDistance.toDouble())) {
                                val target = WalkTarget(
                                    EntityTracker(mesmerizer, false),
                                    speed,
                                    minDistance - 1,
                                )

                                lookTarget.set(EntityTracker(mesmerizer, true))
                                walkTarget.set(target)
                            }
                        } else {
                            mob.addEffect(MobEffectInstance(TransformationPotions.transfixed, effect.duration, effect.amplifier))

                            mob.brain.eraseMemory(WitcheryVampires.mesmerizerMemory)
                            mob.brain.setDefaultActivity(Activity.IDLE)
                            mob.brain.updateActivityFromSchedule(mob.level().dayTime, gameTime)

                        }

                        true
                    }
                }
            }
        )
    }
}
