package net.msrandom.witchery.mutations.entity.ai

import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableMap
import com.google.common.collect.ImmutableSet
import com.mojang.datafixers.util.Pair
import net.minecraft.core.registries.Registries
import net.minecraft.tags.TagKey
import net.minecraft.util.valueproviders.UniformInt
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.behavior.*
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.animal.axolotl.ValidatePlayDead
import net.minecraft.world.entity.schedule.Activity
import net.minecraft.world.item.Item
import net.msrandom.witchery.mutations.WitcheryMutations
import net.msrandom.witchery.mutations.entity.MutationEntities
import net.msrandom.witchery.mutations.entity.Newt
import java.util.*

object NewtAi {
    private const val SPEED_MULTIPLIER_WHEN_MAKING_LOVE = 1.0f
    private const val SPEED_MULTIPLIER_WHEN_TEMPTED_IN_WATER = 1.25f
    private const val SPEED_MULTIPLIER_ON_LAND = 0.5f
    private const val SPEED_MULTIPLIER_WHEN_IDLING_IN_WATER = 1f
    private const val SPEED_MULTIPLIER_WHEN_CHASING_IN_WATER = 1.25f
    private const val SPEED_MULTIPLIER_WHEN_FLEEING_IN_WATER = 1.25f

    @JvmField
    val NEWT_HEALING_ITEM: TagKey<Item> =
        TagKey.create(Registries.ITEM, WitcheryMutations.identifier("newt_healing_food"))

    @JvmField
    val NEWT_BREEDING_ITEM: TagKey<Item> =
        TagKey.create(Registries.ITEM, WitcheryMutations.identifier("newt_breeding_food"))

    @JvmField
    val MEMORY_TYPES = ImmutableList.of(
        MemoryModuleType.BREED_TARGET,
        MemoryModuleType.NEAREST_LIVING_ENTITIES,
        MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
        MemoryModuleType.NEAREST_VISIBLE_PLAYER,
        MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER,
        MemoryModuleType.LOOK_TARGET,
        MemoryModuleType.WALK_TARGET,
        MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
        MemoryModuleType.PATH,
        MemoryModuleType.ATTACK_TARGET,
        MemoryModuleType.ATTACK_COOLING_DOWN,
        MemoryModuleType.NEAREST_VISIBLE_ADULT,
        MemoryModuleType.HURT_BY_ENTITY,
        MemoryModuleType.NEAREST_ATTACKABLE,
        MemoryModuleType.TEMPTING_PLAYER,
        MemoryModuleType.TEMPTATION_COOLDOWN_TICKS,
        MemoryModuleType.IS_TEMPTED,
        MemoryModuleType.HAS_HUNTING_COOLDOWN,
        MemoryModuleType.IS_PANICKING
    )

    @JvmStatic
    fun sensorTypes(): ImmutableList<SensorType<out Sensor<in Newt>>> = ImmutableList.of(
        SensorType.NEAREST_LIVING_ENTITIES,
        SensorType.NEAREST_ADULT,
        SensorType.HURT_BY,
        SensorType.AXOLOTL_ATTACKABLES,
        MutationSensors.newtTemptations,
    )

    internal fun makeBrain(brain: Brain<Newt>): Brain<Newt> {
        initCoreActivity(brain)
        initIdleActivity(brain)
        initFightActivity(brain)
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE))
        brain.setDefaultActivity(Activity.IDLE)
        brain.useDefaultActivity()
        return brain
    }

    private fun initFightActivity(brain: Brain<Newt>) {
        brain.addActivityAndRemoveMemoryWhenStopped(
            Activity.FIGHT,
            0,
            ImmutableList.of(
                StopAttackingIfTargetInvalid.create(),
                SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(NewtAi::getSpeedModifierChasing),
                MeleeAttack.create(20),
                EraseMemoryIf.create(BehaviorUtils::isBreeding, MemoryModuleType.ATTACK_TARGET),
            ),
            MemoryModuleType.ATTACK_TARGET,
        )
    }

    private fun initCoreActivity(brain: Brain<Newt>) {
        brain.addActivity(
            Activity.CORE,
            0,
            ImmutableList.of(
                LookAtTargetSink(45, 90),
                MoveToTargetSink(),
                ValidatePlayDead.create(),
                CountDownCooldownTicks(MemoryModuleType.TEMPTATION_COOLDOWN_TICKS),
            ),
        )
    }

    private fun initIdleActivity(brain: Brain<Newt>) {
        brain.addActivity(
            Activity.IDLE,
            ImmutableList.of(
                Pair.of(
                    0,
                    SetEntityLookTargetSometimes.create(EntityType.PLAYER, 8.0f, UniformInt.of(30, 60))
                ),
                Pair.of(
                    1,
                    AnimalMakeLove(MutationEntities.newt, SPEED_MULTIPLIER_WHEN_MAKING_LOVE, 2)
                ),
                /*Pair.of(
                    2,
                    RunOne(
                        ImmutableList.of(
                            Pair.of(BabyFollowAdult.create(ADULT_FOLLOW_RANGE, NewtAi::getSpeedModifierFleeing), 1),
                            Pair.of(FollowTemptation(NewtAi::getSpeedModifierTempted), 1),
                        ),
                    ),
                ),*/
                Pair.of(
                    3,
                    StartAttacking.create(NewtAi::findNearestValidAttackTarget)
                ),
                Pair.of(3, TryFindWater.create(6, SPEED_MULTIPLIER_ON_LAND)),
                Pair.of(
                    4,
                    GateBehavior(
                        ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT),
                        ImmutableSet.of(),
                        GateBehavior.OrderPolicy.ORDERED,
                        GateBehavior.RunningPolicy.TRY_ALL,
                        ImmutableList.of(
                            Pair.of(RandomStroll.swim(SPEED_MULTIPLIER_WHEN_IDLING_IN_WATER), 2),
                            Pair.of(RandomStroll.stroll(SPEED_MULTIPLIER_ON_LAND, false), 2),
                            Pair.of(
                                SetWalkTargetFromLookTarget.create(
                                    NewtAi::canSetWalkTargetFromLookTarget,
                                    NewtAi::getSpeedModifier,
                                    3,
                                ),
                                3,
                            ),
                            Pair.of(BehaviorBuilder.triggerIf(Newt::isInWaterOrBubble), 5),
                            Pair.of(BehaviorBuilder.triggerIf(Newt::onGround), 5)
                        )
                    )
                )
            )
        )
    }

    private fun canSetWalkTargetFromLookTarget(entity: LivingEntity): Boolean {
        val level = entity.level()
        val lookTarget = entity.getBrain().getMemory(MemoryModuleType.LOOK_TARGET)

        if (lookTarget.isPresent) {
            val lookPos = lookTarget.get().currentBlockPosition()
            return level.isWaterAt(lookPos) == entity.isInWaterOrBubble
        } else {
            return false
        }
    }

    fun updateActivity(newt: Newt) {
        val brain = newt.getBrain()
        val activity = brain.activeNonCoreActivity.orElse(null)

        if (activity != Activity.PLAY_DEAD) {
            brain.setActiveActivityToFirstValid(
                ImmutableList.of(
                    Activity.PLAY_DEAD,
                    Activity.FIGHT,
                    Activity.IDLE,
                )
            )

            if (activity === Activity.FIGHT && brain.activeNonCoreActivity.orElse(null) != Activity.FIGHT) {
                brain.setMemoryWithExpiry(MemoryModuleType.HAS_HUNTING_COOLDOWN, true, 2400L)
            }
        }
    }

    private fun getSpeedModifierChasing(entity: LivingEntity) = if (entity.isInWaterOrBubble) {
        SPEED_MULTIPLIER_WHEN_CHASING_IN_WATER
    } else {
        SPEED_MULTIPLIER_ON_LAND
    }

    private fun getSpeedModifierFleeing(entity: LivingEntity) = if (entity.isInWaterOrBubble) {
        SPEED_MULTIPLIER_WHEN_FLEEING_IN_WATER
    } else {
        SPEED_MULTIPLIER_ON_LAND
    }

    private fun getSpeedModifierTempted(entity: LivingEntity) = if (entity.isInWaterOrBubble) {
        SPEED_MULTIPLIER_WHEN_TEMPTED_IN_WATER
    } else {
        SPEED_MULTIPLIER_ON_LAND
    }

    private fun getSpeedModifier(entity: LivingEntity) = if (entity.isInWaterOrBubble) {
        SPEED_MULTIPLIER_WHEN_IDLING_IN_WATER
    } else {
        SPEED_MULTIPLIER_ON_LAND
    }

    private fun findNearestValidAttackTarget(newt: Newt): Optional<out LivingEntity> {
        return if (BehaviorUtils.isBreeding(newt)) {
            Optional.empty()
        } else {
            newt.getBrain().getMemory(MemoryModuleType.NEAREST_ATTACKABLE)
        }
    }
}
