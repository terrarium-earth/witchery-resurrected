package net.msrandom.witchery.mutations.entity.ai

import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableSet
import com.mojang.datafixers.util.Pair
import net.minecraft.util.valueproviders.UniformInt
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.behavior.*
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.animal.Animal
import net.minecraft.world.entity.schedule.Activity
import net.msrandom.witchery.entity.TameableFlyingMob
import net.msrandom.witchery.entity.ai.FlyingRandomStrollBehavior
import net.msrandom.witchery.mutations.entity.Owl
import net.msrandom.witchery.mutations.entity.WingedMonkey
import java.util.*
import java.util.function.Predicate
import kotlin.jvm.optionals.getOrNull

object FlyingDeliveryAi {
    @JvmStatic
    fun makeWingedMonkeyBrain(monkey: WingedMonkey, brain: Brain<WingedMonkey>) = makeBrain(
        monkey,
        brain,
        WingedMonkey::endDelivery,
        WingedMonkey::ejectPassengers,
    ) { null }

    @JvmStatic
    fun makeOwlBrain(owl: Owl, brain: Brain<Owl>) = makeBrain(
        owl,
        brain,
        Owl::endDelivery,
        Owl::returnHome,
    ) {
        it.brain.getMemory(MemoryModuleType.NEAREST_ATTACKABLE).getOrNull()
    }

    @JvmStatic
    fun <T : TameableFlyingMob> makeBrain(
        mob: T,
        brain: Brain<T>,
        endDelivery: (T) -> Unit,
        cancelDelivery: (T) -> Unit,
        findAttackTarget: (T) -> LivingEntity?,
    ): Brain<T> {
        val coreBehaviors = ImmutableList.of<BehaviorControl<in T>>(
            Swim(0.8f),
            TameablePanic(1f),
            LookAtTargetSink(45, 90),
            MoveToTargetSink(),
        )

        @Suppress("UNCHECKED_CAST")
        val idleBehaviors = ImmutableList.of<Pair<Int, out BehaviorControl<in T>>>(
            Pair.of(
                0,
                SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6.0f, UniformInt.of(30, 60))
            ),

            Pair.of(
                1,
                FollowOwner(1.0, 5.0f, 14.0f)
            ),

            Pair.of(2, AnimalMakeLove((mob.type as EntityType<out Animal>), 0.8f, 2)),
            Pair.of(3, RandomLookAround(UniformInt.of(150, 250), 30.0F, 0.0F, 0.0F)),
            Pair.of(
                4,
                RunOne(
                    ImmutableList.of(
                        Pair.of(FlyingRandomStrollBehavior.make(0.3f), 2),
                        Pair.of(SetWalkTargetFromLookTarget.create(0.3f, 3), 2),
                        Pair.of(DoNothing(30, 60), 1),
                    )
                )
            ),
            Pair.of(
                10,
                // TODO Check attack timestamp
                StartAttacking.create(Predicate<T> { !it.isBaby }) { tameable ->
                    val owner = tameable.owner

                    if (owner != null) {
                        owner.lastHurtByMob?.let {
                            return@create Optional.of(it)
                        }

                        owner.lastHurtMob?.let {
                            if (it != tameable) {
                                return@create Optional.of(it)
                            }
                        }
                    }

                    if (tameable.lastHurtByMob == owner) {
                        return@create Optional.empty()
                    }

                    tameable.lastHurtByMob?.let {
                        return@create Optional.of(it)
                    }

                    return@create Optional.ofNullable(findAttackTarget(tameable))
                }
            ),
        )

        val fightBehaviors = ImmutableList.of(
            StopAttackingIfTargetInvalid.create(Predicate {
                mob.lastHurtByMob == it && mob.isOrderedToSit
            }),
            SetWalkTargetFromAttackTargetIfTargetOutOfReach.create(1.0f),
            MeleeAttack.create(20),
        )

        val sittingBehaviors = ImmutableList.of<Pair<Int, out BehaviorControl<in T>>>(
            Pair.of(
                0,
                GateBehavior(
                    emptyMap(),
                    emptySet(),
                    GateBehavior.OrderPolicy.ORDERED,
                    GateBehavior.RunningPolicy.RUN_ONE,
                    listOf(
                        Pair.of(
                            GoToGround.make(0.6f),
                            0,
                        ),
                        Pair.of(SitWhenOrderedTo, 1),
                    )
                ),
            ),
            Pair.of(
                2,
                SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6.0f, UniformInt.of(30, 60))
            ),
            Pair.of(3, RandomLookAround(UniformInt.of(150, 250), 30.0F, 0.0F, 0.0F)),
            Pair.of(4, StartAttacking.create(Predicate(TameableFlyingMob::isBaby).negate()) {
                val owner = it.owner

                Optional.ofNullable(owner?.lastHurtByMob)
            })
        )

        val deliveryBehaviors = ImmutableList.of<Pair<Int, out BehaviorControl<in T>>>(
            Pair.of(0, SetWalkTargetFromTarget.makePickupTarget(1.25f, 100, 0.5, cancelDelivery)),
            Pair.of(1, SetWalkTargetFromTarget.makeDeliveryTarget(1.25f, cancelDelivery)),
            Pair.of(2, EndDelivery.make(endDelivery)),
        )

        brain.addActivity(Activity.CORE, 0, coreBehaviors)
        brain.addActivity(Activity.IDLE, idleBehaviors)

        brain.setCoreActivities(setOf(Activity.CORE))
        brain.setDefaultActivity(Activity.IDLE)
        brain.setActiveActivityIfPossible(Activity.IDLE)

        brain.addActivityAndRemoveMemoryWhenStopped(
            Activity.FIGHT,
            10,
            fightBehaviors,
            MemoryModuleType.ATTACK_TARGET,
        )

        brain.addActivityWithConditions(
            MutationActivities.delivering,
            deliveryBehaviors,
            ImmutableSet.of(Pair.of(MutationMemoryModules.deliveryTarget, MemoryStatus.VALUE_PRESENT)),
        )

        brain.addActivityWithConditions(
            MutationActivities.sitting,
            sittingBehaviors,
            ImmutableSet.of(Pair.of(MutationMemoryModules.orderedToSit, MemoryStatus.VALUE_PRESENT)),
        )

        return brain
    }

    @JvmStatic
    fun wingedMonkeyBrainProvider(): Brain.Provider<WingedMonkey> {
        val sensorTypes: List<SensorType<out Sensor<in WingedMonkey>>> = listOf(
            SensorType.NEAREST_LIVING_ENTITIES,
            SensorType.NEAREST_PLAYERS,
            SensorType.HURT_BY,
            MutationSensors.orderedToSit,
        )

        return Brain.provider(
            listOf(
                MemoryModuleType.PATH,
                MemoryModuleType.LOOK_TARGET,
                MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
                MemoryModuleType.WALK_TARGET,
                MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
                MemoryModuleType.HURT_BY,
                MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM,
                MemoryModuleType.IS_PANICKING,
                MemoryModuleType.ATTACK_TARGET,
                MemoryModuleType.ATTACK_COOLING_DOWN,
                MutationMemoryModules.pickupTarget,
                MutationMemoryModules.cantReachPickTargetSince,
                MutationMemoryModules.deliveryTarget,
                MutationMemoryModules.orderedToSit,
            ),
            sensorTypes,
        )
    }

    @JvmStatic
    fun owlBrainProvider(): Brain.Provider<Owl> {
        val sensorTypes: List<SensorType<out Sensor<in Owl>>> = listOf(
            SensorType.NEAREST_LIVING_ENTITIES,
            SensorType.NEAREST_PLAYERS,
            SensorType.HURT_BY,
            MutationSensors.orderedToSit,
            MutationSensors.owlAttackables,
        )

        return Brain.provider(
            listOf(
                MemoryModuleType.PATH,
                MemoryModuleType.LOOK_TARGET,
                MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
                MemoryModuleType.WALK_TARGET,
                MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
                MemoryModuleType.HURT_BY,
                MemoryModuleType.NEAREST_VISIBLE_WANTED_ITEM,
                MemoryModuleType.IS_PANICKING,
                MemoryModuleType.ATTACK_TARGET,
                MemoryModuleType.ATTACK_COOLING_DOWN,
                MemoryModuleType.NEAREST_ATTACKABLE,
                MutationMemoryModules.deliveryTarget,
                MutationMemoryModules.returnTarget,
                MutationMemoryModules.orderedToSit,
            ),
            sensorTypes,
        )
    }

    @JvmStatic
    fun updateActivity(brain: Brain<out TameableFlyingMob>) {
        brain.setActiveActivityToFirstValid(
            ImmutableList.of(
                MutationActivities.delivering,
                Activity.FIGHT,
                MutationActivities.sitting,
                Activity.IDLE,
            ),
        )
    }
}
