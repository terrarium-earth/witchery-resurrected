package net.msrandom.witchery.covens.entity.ai

import net.msrandom.witchery.covens.WitcheryCovens
import com.google.common.collect.ImmutableList
import com.google.common.collect.ImmutableMap
import com.google.common.collect.ImmutableSet
import com.mojang.datafixers.util.Pair
import net.minecraft.core.registries.Registries
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.Brain
import net.minecraft.world.entity.ai.behavior.*
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder
import net.minecraft.world.entity.ai.behavior.declarative.Trigger
import net.minecraft.world.entity.ai.memory.MemoryModuleType
import net.minecraft.world.entity.ai.memory.MemoryStatus
import net.minecraft.world.entity.ai.memory.WalkTarget
import net.minecraft.world.entity.ai.sensing.Sensor
import net.minecraft.world.entity.ai.sensing.SensorType
import net.minecraft.world.entity.ai.village.poi.PoiTypes
import net.minecraft.world.entity.schedule.Activity
import net.minecraft.world.entity.schedule.Schedule
import net.msrandom.kotlinutils.registry.ContentRegistrar
import net.msrandom.witchery.covens.entity.EntityCovenWitch
import net.msrandom.witchery.covens.entity.ai.job.GoToPotentialJobSite
import net.msrandom.witchery.covens.entity.ai.job.WorkWithCauldron
import net.msrandom.witchery.covens.entity.ai.job.YieldJobSite
import net.msrandom.witchery.covens.entity.ai.target.OwnerHurtTarget
import net.msrandom.witchery.covens.entity.ai.target.OwnerLastHurtSensor
import net.msrandom.witchery.covens.entity.ai.target.RangedAttack
import net.msrandom.witchery.init.WitcheryPointsOfInterest
import net.msrandom.witchery.util.getValue
import java.util.*
import java.util.function.Function

object CovenWitchAi : ContentRegistrar<MemoryModuleType<*>>(
    Registries.MEMORY_MODULE_TYPE,
    WitcheryCovens.MOD_ID,
) {
    val sensorRegistrar = ContentRegistrar(Registries.SENSOR_TYPE, WitcheryCovens.MOD_ID)

    @JvmStatic
    val ownerLastHurtEntity by register("owner_last_hurt") {
        MemoryModuleType<LivingEntity>(Optional.empty())
    }

    @JvmStatic
    val timeOwnerLastHurt by register("time_owner_last_hurt") {
        MemoryModuleType<Int>(Optional.empty())
    }

    val ownerLastHurtSensor by sensorRegistrar.register("owner_last_hurt") {
        SensorType(::OwnerLastHurtSensor)
    }

    private fun minimalLook(): Pair<Int, RunOne<in EntityCovenWitch>> = Pair.of(
        5,
        RunOne(
            listOf(
                Pair.of(SetEntityLookTarget.create(WitcheryCovens.covenWitch, 8.0F), 2),
                Pair.of(SetEntityLookTarget.create(EntityType.VILLAGER, 8.0F), 2),
                Pair.of(SetEntityLookTarget.create(EntityType.PLAYER, 8.0F), 2),
                Pair.of(DoNothing(30, 60), 8),
            ),
        ),
    )

    private fun workActivities(speedModifier: Float, minimalLook: Pair<Int, RunOne<in EntityCovenWitch>>): ImmutableList<Pair<Int, out BehaviorControl<in EntityCovenWitch>>> {
        return ImmutableList.of(
            minimalLook,
            Pair.of(
                5,
                RunOne(
                    listOf(
                        Pair.of(WorkWithCauldron(), 7),
                        Pair.of(StrollAroundPoi.create(MemoryModuleType.JOB_SITE, 0.8F, 4), 2),
                        Pair.of(StrollToPoi.create(MemoryModuleType.JOB_SITE, 0.8F, 1, 10), 5),
                    )
                )
            ),
            Pair.of(2, SetWalkTargetFromBlockMemory.create(MemoryModuleType.JOB_SITE, speedModifier, 9, 100, 1200)),
        )
    }

    fun makeBrain(witch: EntityCovenWitch, brain: Brain<EntityCovenWitch>): Brain<EntityCovenWitch> {
        val speedModifier = 1F

        val minimalLook = minimalLook()

        val fullLook = Pair.of(
            5,
            RunOne(
                listOf(
                    Pair.of(SetEntityLookTarget.create(EntityType.CAT, 8.0f), 8),
                    Pair.of(SetEntityLookTarget.create(EntityType.VILLAGER, 8.0f), 2),
                    Pair.of(SetEntityLookTarget.create(WitcheryCovens.covenWitch, 8.0f), 2),
                    Pair.of(SetEntityLookTarget.create(EntityType.PLAYER, 8.0f), 2),
                    Pair.of(
                        SetEntityLookTarget.create(
                            MobCategory.CREATURE,
                            8.0f
                        ), 1
                    ),
                    Pair.of(
                        SetEntityLookTarget.create(
                            MobCategory.WATER_CREATURE,
                            8.0f
                        ), 1
                    ),
                    Pair.of(
                        SetEntityLookTarget.create(
                            MobCategory.AXOLOTLS,
                            8.0f
                        ), 1
                    ),
                    Pair.of(
                        SetEntityLookTarget.create(
                            MobCategory.UNDERGROUND_WATER_CREATURE,
                            8.0f
                        ), 1
                    ),
                    Pair.of(
                        SetEntityLookTarget.create(
                            MobCategory.WATER_AMBIENT,
                            8.0f
                        ), 1
                    ),
                    Pair.of(
                        SetEntityLookTarget.create(
                            MobCategory.MONSTER,
                            8.0f
                        ),
                        1
                    ),
                    Pair.of(DoNothing(30, 60), 2),
                )
            )
        )

        val baseBehaviors: List<Pair<Int, out BehaviorControl<in EntityCovenWitch>>> = listOf(
            Pair.of(0, Swim(0.8F)),
            Pair.of(0, InteractWithDoor.create()),
            Pair.of(0, LookAtTargetSink(45, 90)),
            Pair.of(0, WakeUp.create()),
            Pair.of(0, SetRaidStatus.create()),
            Pair.of(0, MoveToTargetSink()),
            Pair.of(
                6,
                AcquirePoi.create(
                    { it.`is`(WitcheryPointsOfInterest.witchCauldron) },
                    MemoryModuleType.JOB_SITE,
                    true,
                    Optional.empty(),
                )
            ),
        )

        val idleBehaviors: List<Pair<Int, out BehaviorControl<in EntityCovenWitch>>> = listOf(
            Pair.of(
                2,
                RunOne(
                    listOf(
                        Pair.of(
                            InteractWith.of(
                                WitcheryCovens.covenWitch,
                                8,
                                MemoryModuleType.INTERACTION_TARGET,
                                speedModifier,
                                2
                            ), 2
                        ),
                        Pair.of(
                            InteractWith.of(
                                EntityType.CAT,
                                8,
                                MemoryModuleType.INTERACTION_TARGET,
                                speedModifier,
                                2
                            ), 1
                        ),
                        Pair.of(VillageBoundRandomStroll.create(speedModifier), 1),
                        Pair.of(SetWalkTargetFromLookTarget.create(speedModifier, 2), 1),
                        Pair.of(DoNothing(30, 60), 1),
                    )
                )
            ),
            fullLook,
            Pair.of(2, OwnerHurtTarget()),
            Pair.of(10, StartAttacking.create(::findNearestValidAttackTarget)),
            Pair.of(99, UpdateActivityFromSchedule.create()),
        )

        brain.addActivity(
            Activity.CORE,
            ImmutableList.copyOf(
                baseBehaviors + listOf(
                    Pair.of(
                        10,
                        AcquirePoi.create(
                            { it.`is`(PoiTypes.HOME) },
                            MemoryModuleType.HOME,
                            false,
                            Optional.empty(),
                        )
                    ),
                    Pair.of(
                        10,
                        AcquirePoi.create(
                            { it.`is`(PoiTypes.MEETING) },
                            MemoryModuleType.MEETING_POINT,
                            true,
                            Optional.empty(),
                        )
                    ),
                )
            ),
        )

        brain.addActivity(Activity.IDLE, ImmutableList.copyOf(idleBehaviors))

        brain.addActivityWithConditions(
            Activity.WORK,
            ImmutableList.copyOf(workActivities(speedModifier, minimalLook) + Pair.of(99, UpdateActivityFromSchedule.create())),
            ImmutableSet.of(
                Pair.of(
                    MemoryModuleType.JOB_SITE,
                    MemoryStatus.VALUE_PRESENT,
                )
            ),
        )

        brain.addActivity(
            Activity.REST,
            ImmutableList.of(
                Pair.of(2, SetWalkTargetFromBlockMemory.create(MemoryModuleType.HOME, speedModifier, 1, 150, 1200)),
                Pair.of(3, ValidateNearbyPoi.create({ it.`is`(PoiTypes.HOME) }, MemoryModuleType.HOME)),
                Pair.of(3, SleepInBed()),
                Pair.of(
                    5,
                    RunOne(
                        ImmutableMap.of(MemoryModuleType.HOME, MemoryStatus.VALUE_ABSENT),
                        listOf(
                            Pair.of(SetClosestHomeAsWalkTarget.create(speedModifier), 1),
                            Pair.of(InsideBrownianWalk.create(speedModifier), 4),
                            Pair.of(GoToClosestVillage.create(speedModifier, 4), 2),
                            Pair.of(DoNothing(20, 40), 2)
                        ),
                    )
                ),
                minimalLook,
                Pair.of(99, UpdateActivityFromSchedule.create()),
            )
        )

        brain.addActivity(Activity.PRE_RAID, ImmutableList.of(
            Pair.of(
                0,
                TriggerGate.triggerOneShuffled(
                    ImmutableList.of(
                        Pair.of(
                            SetWalkTargetFromBlockMemory.create(
                                MemoryModuleType.MEETING_POINT,
                                speedModifier * 1.5f,
                                2,
                                150,
                                200
                            ),
                            6,
                        ),
                        Pair.of(
                            VillageBoundRandomStroll.create(speedModifier * 1.5f),
                            2,
                        ),
                    ),
                ),
            ),
            minimalLook,
            Pair.of(99, ResetRaidStatus.create())
        ))

        brain.addActivityAndRemoveMemoryWhenStopped(
            Activity.FIGHT,
            10,
            ImmutableList.of(
                StopAttackingIfTargetInvalid.create {
                    !isNearestValidAttackTarget(witch, it)
                },
                RangedAttack(),
                BehaviorBuilder.create(Function { instance ->
                    instance.group(
                        instance.registered(MemoryModuleType.WALK_TARGET),
                        instance.registered(MemoryModuleType.LOOK_TARGET),
                        instance.present(MemoryModuleType.ATTACK_TARGET),
                        instance.registered(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                    ).apply(
                        instance
                    ) { walkTarget, lookTarget, attackTarget, nearestVisibleLivingEntities ->
                        Trigger { _, mob, _ ->
                            val attackTarget = instance.get(attackTarget)
                            val nearestEntities = instance.tryGet(nearestVisibleLivingEntities)
                            if (nearestEntities.isPresent && attackTarget in nearestEntities.get() && mob.distanceToSqr(attackTarget) < 100) {
                                walkTarget.erase()
                            } else {
                                lookTarget.set(EntityTracker(attackTarget, true))
                                walkTarget.set(
                                    WalkTarget(
                                        EntityTracker(attackTarget, false),
                                        1f,
                                        0,
                                    ),
                                )
                            }

                            true
                        }
                    }
                })
            ),
            MemoryModuleType.ATTACK_TARGET,
        )

        brain.setCoreActivities(setOf(Activity.CORE))

        brain.schedule = Schedule.VILLAGER_DEFAULT
        brain.setDefaultActivity(Activity.IDLE)
        brain.setActiveActivityIfPossible(Activity.IDLE)
        brain.updateActivityFromSchedule(witch.level().dayTime, witch.level().gameTime)

        return brain
    }

    fun makeCauldronSummonBrain(brain: Brain<EntityCovenWitch>): Brain<EntityCovenWitch> {
        val speedModifier = 1F

        val minimalLook = minimalLook()

        val baseBehaviors: List<Pair<Int, out BehaviorControl<in EntityCovenWitch>>> = listOf(
            Pair.of(0, Swim(0.8F)),
            Pair.of(0, InteractWithDoor.create()),
            Pair.of(0, LookAtTargetSink(45, 90)),
            Pair.of(0, WakeUp.create()),
            Pair.of(0, MoveToTargetSink()),
            Pair.of(
                6,
                AcquirePoi.create(
                    { it.`is`(WitcheryPointsOfInterest.witchCauldron) },
                    MemoryModuleType.JOB_SITE,
                    true,
                    Optional.empty(),
                )
            ),
        )

        brain.addActivity(
            Activity.CORE,
            ImmutableList.copyOf(baseBehaviors),
        )

        brain.addActivity(
            Activity.IDLE, ImmutableList.copyOf(
                workActivities(speedModifier, minimalLook),
            )
        )

        brain.setCoreActivities(setOf(Activity.CORE))

        brain.schedule = Schedule.EMPTY
        brain.setDefaultActivity(Activity.IDLE)
        brain.setActiveActivityIfPossible(Activity.IDLE)

        return brain
    }

    fun makeRitualSummonBrain(brain: Brain<EntityCovenWitch>): Brain<*> {
        val baseBehaviors: List<Pair<Int, out BehaviorControl<in EntityCovenWitch>>> = listOf(
            Pair.of(0, Swim(0.8F)),
            Pair.of(0, WakeUp.create()),
        )

        brain.addActivity(Activity.CORE, ImmutableList.copyOf(baseBehaviors))

        brain.addActivity(Activity.IDLE, ImmutableList.copyOf(ImmutableList.of()))

        brain.setCoreActivities(setOf(Activity.CORE))

        brain.schedule = Schedule.EMPTY
        brain.setDefaultActivity(Activity.IDLE)
        brain.setActiveActivityIfPossible(Activity.IDLE)

        return brain
    }

    private fun isNearestValidAttackTarget(witch: EntityCovenWitch, target: LivingEntity?) =
        findNearestValidAttackTarget(witch).filter { it === target }.isPresent

    private fun findNearestValidAttackTarget(witch: EntityCovenWitch): Optional<out LivingEntity?> {
        val angryAt = BehaviorUtils.getLivingEntityFromUUIDMemory(witch, MemoryModuleType.ANGRY_AT)

        if (angryAt.isPresent && Sensor.isEntityAttackableIgnoringLineOfSight(witch, angryAt.get())) {
            return angryAt
        }

        return Optional.empty()
    }

    fun wasHurtBy(witch: PathfinderMob, target: LivingEntity) {
        if (Sensor.isEntityAttackableIgnoringLineOfSight(witch, target) && !BehaviorUtils.isOtherTargetMuchFurtherAwayThanCurrentAttackTarget(witch, target, 4.0)) {
            witch.getBrain().eraseMemory(MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE)
            witch.getBrain().setMemoryWithExpiry(MemoryModuleType.ANGRY_AT, target.getUUID(), 600L)
        }
    }
}
